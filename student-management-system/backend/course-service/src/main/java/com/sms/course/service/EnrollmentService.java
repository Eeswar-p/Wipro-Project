package com.sms.course.service;

import com.sms.common.constant.RoleConstants;
import com.sms.common.event.CourseEnrolledEvent;
import com.sms.common.exception.BusinessRuleException;
import com.sms.common.exception.ConflictException;
import com.sms.common.exception.ResourceNotFoundException;
import com.sms.course.client.StudentClient;
import com.sms.course.dto.EnrollRequest;
import com.sms.course.dto.EnrollmentResponse;
import com.sms.course.dto.StudentSummaryDto;
import com.sms.course.entity.CourseOffering;
import com.sms.course.entity.Enrollment;
import com.sms.course.entity.EnrollmentStatus;
import com.sms.course.kafka.CourseEventProducer;
import com.sms.course.repository.CourseOfferingRepository;
import com.sms.course.repository.EnrollmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseOfferingRepository offeringRepository;
    private final StudentClient studentClient;
    private final CourseEventProducer courseEventProducer;

    public EnrollmentService(
            EnrollmentRepository enrollmentRepository,
            CourseOfferingRepository offeringRepository,
            StudentClient studentClient,
            CourseEventProducer courseEventProducer
    ) {
        this.enrollmentRepository = enrollmentRepository;
        this.offeringRepository = offeringRepository;
        this.studentClient = studentClient;
        this.courseEventProducer = courseEventProducer;
    }

    @Transactional
    public EnrollmentResponse enroll(EnrollRequest request, Long callerAuthUserId, boolean isAdmin) {
        StudentSummaryDto student;
        if (isAdmin) {
            if (request.studentId() == null) {
                throw new BusinessRuleException("studentId is required for admin enrollment", HttpStatus.BAD_REQUEST);
            }
            student = studentClient.getStudentById(request.studentId());
        } else {
            student = studentClient.getMyProfile();
            if (request.studentId() != null && !request.studentId().equals(student.id())) {
                throw new AccessDeniedException("Students cannot enroll on behalf of another student");
            }
        }

        if (!"ACTIVE".equalsIgnoreCase(student.academicStatus())) {
            throw new BusinessRuleException("Only ACTIVE students can enroll in courses", HttpStatus.UNPROCESSABLE_ENTITY);
        }

        CourseOffering offering = offeringRepository.findById(request.offeringId())
                .orElseThrow(() -> new ResourceNotFoundException("Course offering not found with id: " + request.offeringId()));

        if (!offering.isEnrollmentOpen()) {
            throw new BusinessRuleException("Enrollment is closed for this offering", HttpStatus.UNPROCESSABLE_ENTITY);
        }

        Optional<Enrollment> existingOpt = enrollmentRepository.findByStudentIdAndOfferingId(student.id(), offering.getId());
        if (existingOpt.isPresent() && existingOpt.get().getStatus() == EnrollmentStatus.ENROLLED) {
            throw new ConflictException("Student is already enrolled in this offering");
        }

        if (offering.getEnrolledCount() >= offering.getMaxSeats()) {
            throw new ConflictException("Course offering is full");
        }

        try {
            offering.setEnrolledCount(offering.getEnrolledCount() + 1);
            offeringRepository.save(offering);
        } catch (ObjectOptimisticLockingFailureException ex) {
            throw new ConflictException("Offering seat count changed concurrently; please retry");
        }

        Enrollment enrollment = existingOpt.orElseGet(Enrollment::new);
        enrollment.setStudentId(student.id());
        enrollment.setAuthUserId(student.authUserId());
        enrollment.setOffering(offering);
        enrollment.setStatus(EnrollmentStatus.ENROLLED);
        enrollment.setEnrolledAt(Instant.now());
        enrollment.setDroppedAt(null);

        Enrollment saved = enrollmentRepository.save(enrollment);

        CourseEnrolledEvent event = new CourseEnrolledEvent(
                saved.getId(),
                saved.getStudentId(),
                saved.getAuthUserId(),
                offering.getId(),
                offering.getCourse().getCode(),
                offering.getCourse().getTitle(),
                offering.getAcademicTerm()
        );
        publishAfterCommit(event);

        return EnrollmentResponse.from(saved);
    }

    @Transactional
    public void dropEnrollment(Long enrollmentId, Long callerAuthUserId, boolean isAdmin) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with id: " + enrollmentId));

        if (!isAdmin && !enrollment.getAuthUserId().equals(callerAuthUserId)) {
            throw new AccessDeniedException("You do not have permission to drop this enrollment");
        }

        CourseOffering offering = enrollment.getOffering();
        if (!isAdmin && !offering.isEnrollmentOpen()) {
            throw new BusinessRuleException("Cannot drop course after enrollment has closed", HttpStatus.UNPROCESSABLE_ENTITY);
        }
        if (enrollment.getStatus() == EnrollmentStatus.DROPPED) {
            throw new BusinessRuleException("Enrollment is already dropped", HttpStatus.UNPROCESSABLE_ENTITY);
        }

        enrollment.setStatus(EnrollmentStatus.DROPPED);
        enrollment.setDroppedAt(Instant.now());
        enrollmentRepository.save(enrollment);

        offering.setEnrolledCount(Math.max(0, offering.getEnrolledCount() - 1));
        offeringRepository.save(offering);
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getStudentEnrollments(Long studentId, Long callerAuthUserId, boolean isAdminOrFaculty) {
        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(studentId);
        if (!isAdminOrFaculty) {
            boolean ownsAny = enrollments.stream().allMatch(e -> e.getAuthUserId().equals(callerAuthUserId));
            if (!ownsAny || (enrollments.isEmpty() && !studentClient.getMyProfile().id().equals(studentId))) {
                throw new AccessDeniedException("You do not have permission to view these enrollments");
            }
        }
        return enrollments.stream().map(EnrollmentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getOfferingRoster(Long offeringId) {
        if (!offeringRepository.existsById(offeringId)) {
            throw new ResourceNotFoundException("Course offering not found with id: " + offeringId);
        }
        return enrollmentRepository.findByOfferingId(offeringId).stream()
                .map(EnrollmentResponse::from)
                .toList();
    }

    private void publishAfterCommit(CourseEnrolledEvent event) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    courseEventProducer.publishCourseEnrolled(event);
                }
            });
        } else {
            courseEventProducer.publishCourseEnrolled(event);
        }
    }

    public static boolean isAdmin(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> RoleConstants.ROLE_ADMIN.equals(a.getAuthority()));
    }

    public static boolean isAdminOrFaculty(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> RoleConstants.ROLE_ADMIN.equals(a.getAuthority())
                        || RoleConstants.ROLE_FACULTY.equals(a.getAuthority()));
    }
}

