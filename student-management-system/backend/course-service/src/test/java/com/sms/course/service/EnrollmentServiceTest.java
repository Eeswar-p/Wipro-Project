package com.sms.course.service;

import com.sms.common.event.CourseEnrolledEvent;
import com.sms.common.exception.BusinessRuleException;
import com.sms.common.exception.ConflictException;
import com.sms.course.client.StudentClient;
import com.sms.course.dto.EnrollRequest;
import com.sms.course.dto.EnrollmentResponse;
import com.sms.course.dto.StudentSummaryDto;
import com.sms.course.entity.*;
import com.sms.course.kafka.CourseEventProducer;
import com.sms.course.repository.CourseOfferingRepository;
import com.sms.course.repository.EnrollmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private CourseOfferingRepository offeringRepository;

    @Mock
    private StudentClient studentClient;

    private List<CourseEnrolledEvent> publishedEvents;
    private EnrollmentService enrollmentService;

    private StudentSummaryDto activeStudent;
    private CourseOffering openOffering;

    @BeforeEach
    void setUp() {
        publishedEvents = new ArrayList<>();
        CourseEventProducer stubProducer = new CourseEventProducer(null) {
            @Override
            public void publishCourseEnrolled(CourseEnrolledEvent payload) {
                publishedEvents.add(payload);
            }
        };
        enrollmentService = new EnrollmentService(
                enrollmentRepository,
                offeringRepository,
                studentClient,
                stubProducer
        );
        activeStudent = new StudentSummaryDto(5L, 50L, "SMS2026-D1-00050", "Alice", "alice@sms.local", "ACTIVE");

        Department dept = new Department();
        dept.setId(1L);
        dept.setCode("CSE");

        Course course = new Course();
        course.setId(10L);
        course.setDepartment(dept);
        course.setCode("CS101");
        course.setTitle("Intro to CS");

        openOffering = new CourseOffering();
        openOffering.setId(100L);
        openOffering.setCourse(course);
        openOffering.setAcademicTerm("2026-FALL");
        openOffering.setSection("A");
        openOffering.setMaxSeats(30);
        openOffering.setEnrolledCount(5);
        openOffering.setEnrollmentOpen(true);
    }

    @Test
    void enroll_studentSelfEnroll_publishesEventAfterCommit() {
        when(studentClient.getMyProfile()).thenReturn(activeStudent);
        when(offeringRepository.findById(100L)).thenReturn(Optional.of(openOffering));
        when(enrollmentRepository.findByStudentIdAndOfferingId(5L, 100L)).thenReturn(Optional.empty());
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(inv -> {
            Enrollment e = inv.getArgument(0);
            e.setId(900L);
            return e;
        });

        TransactionSynchronizationManager.initSynchronization();
        try {
            EnrollmentResponse res = enrollmentService.enroll(new EnrollRequest(100L, null), 50L, false);
            assertThat(res.id()).isEqualTo(900L);
            assertThat(openOffering.getEnrolledCount()).isEqualTo(6);

            assertThat(publishedEvents).isEmpty();
            for (TransactionSynchronization sync : TransactionSynchronizationManager.getSynchronizations()) {
                sync.afterCommit();
            }
            assertThat(publishedEvents).hasSize(1);
            assertThat(publishedEvents.get(0).enrollmentId()).isEqualTo(900L);
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void enroll_inactiveStudent_throwsBusinessRule() {
        StudentSummaryDto suspended = new StudentSummaryDto(5L, 50L, "SMS2026-D1-00050", "Alice", "alice@sms.local", "SUSPENDED");
        when(studentClient.getMyProfile()).thenReturn(suspended);

        assertThatThrownBy(() -> enrollmentService.enroll(new EnrollRequest(100L, null), 50L, false))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void enroll_closedOffering_throwsBusinessRule() {
        openOffering.setEnrollmentOpen(false);
        when(studentClient.getMyProfile()).thenReturn(activeStudent);
        when(offeringRepository.findById(100L)).thenReturn(Optional.of(openOffering));

        assertThatThrownBy(() -> enrollmentService.enroll(new EnrollRequest(100L, null), 50L, false))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void enroll_duplicateEnrolled_throwsConflict() {
        Enrollment existing = new Enrollment();
        existing.setStatus(EnrollmentStatus.ENROLLED);
        when(studentClient.getMyProfile()).thenReturn(activeStudent);
        when(offeringRepository.findById(100L)).thenReturn(Optional.of(openOffering));
        when(enrollmentRepository.findByStudentIdAndOfferingId(5L, 100L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> enrollmentService.enroll(new EnrollRequest(100L, null), 50L, false))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void enroll_fullOffering_throwsConflict() {
        openOffering.setEnrolledCount(30);
        openOffering.setMaxSeats(30);
        when(studentClient.getMyProfile()).thenReturn(activeStudent);
        when(offeringRepository.findById(100L)).thenReturn(Optional.of(openOffering));
        when(enrollmentRepository.findByStudentIdAndOfferingId(5L, 100L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> enrollmentService.enroll(new EnrollRequest(100L, null), 50L, false))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void enroll_reEnrollAfterDropped_succeeds() {
        Enrollment dropped = new Enrollment();
        dropped.setId(901L);
        dropped.setStatus(EnrollmentStatus.DROPPED);
        when(studentClient.getMyProfile()).thenReturn(activeStudent);
        when(offeringRepository.findById(100L)).thenReturn(Optional.of(openOffering));
        when(enrollmentRepository.findByStudentIdAndOfferingId(5L, 100L)).thenReturn(Optional.of(dropped));
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(inv -> inv.getArgument(0));

        EnrollmentResponse res = enrollmentService.enroll(new EnrollRequest(100L, null), 50L, false);
        assertThat(res.status()).isEqualTo(EnrollmentStatus.ENROLLED);
        assertThat(openOffering.getEnrolledCount()).isEqualTo(6);
    }

    @Test
    void dropEnrollment_decrementsCountAndBlocksNonOwner() {
        Enrollment enrollment = new Enrollment();
        enrollment.setId(900L);
        enrollment.setAuthUserId(50L);
        enrollment.setOffering(openOffering);
        enrollment.setStatus(EnrollmentStatus.ENROLLED);

        when(enrollmentRepository.findById(900L)).thenReturn(Optional.of(enrollment));

        assertThatThrownBy(() -> enrollmentService.dropEnrollment(900L, 999L, false))
                .isInstanceOf(AccessDeniedException.class);

        enrollmentService.dropEnrollment(900L, 50L, false);
        assertThat(enrollment.getStatus()).isEqualTo(EnrollmentStatus.DROPPED);
        assertThat(openOffering.getEnrolledCount()).isEqualTo(4);
    }
}
