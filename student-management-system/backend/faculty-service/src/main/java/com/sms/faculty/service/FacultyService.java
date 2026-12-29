package com.sms.faculty.service;

import com.sms.common.constant.RoleConstants;
import com.sms.common.dto.ApiPageResponse;
import com.sms.common.exception.BusinessRuleException;
import com.sms.common.exception.ConflictException;
import com.sms.common.exception.ResourceNotFoundException;
import com.sms.faculty.client.CourseClient;
import com.sms.faculty.dto.*;
import com.sms.faculty.entity.Faculty;
import com.sms.faculty.entity.FacultyAssignment;
import com.sms.faculty.entity.FacultyStatus;
import com.sms.faculty.kafka.FacultyEventListener;
import com.sms.faculty.repository.FacultyAssignmentRepository;
import com.sms.faculty.repository.FacultyRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class FacultyService {

    private final FacultyRepository facultyRepository;
    private final FacultyAssignmentRepository assignmentRepository;
    private final CourseClient courseClient;

    public FacultyService(
            FacultyRepository facultyRepository,
            FacultyAssignmentRepository assignmentRepository,
            CourseClient courseClient
    ) {
        this.facultyRepository = facultyRepository;
        this.assignmentRepository = assignmentRepository;
        this.courseClient = courseClient;
    }

    @Transactional(readOnly = true)
    public FacultyResponse getMyProfile(Long authUserId) {
        Faculty faculty = facultyRepository.findByAuthUserId(authUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty profile not found"));
        return FacultyResponse.from(faculty);
    }

    @Transactional(readOnly = true)
    public List<FacultyAssignmentResponse> getMyAssignedCourses(Long authUserId) {
        Faculty faculty = facultyRepository.findByAuthUserId(authUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty profile not found"));
        List<FacultyAssignment> assignments = assignmentRepository.findByFacultyId(faculty.getId());
        if (assignments.isEmpty()) {
            return List.of();
        }
        String idsCsv = assignments.stream()
                .map(a -> String.valueOf(a.getOfferingId()))
                .collect(Collectors.joining(","));
        Map<Long, OfferingSummaryDto> offeringsById = courseClient.getOfferingsByIds(idsCsv).stream()
                .collect(Collectors.toMap(OfferingSummaryDto::id, Function.identity(), (a, b) -> a));

        return assignments.stream()
                .map(a -> new FacultyAssignmentResponse(
                        a.getId(),
                        faculty.getId(),
                        a.getOfferingId(),
                        a.getAcademicTerm(),
                        a.getAssignedAt(),
                        offeringsById.get(a.getOfferingId())
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public ApiPageResponse<FacultyResponse> listFaculty(
            Long departmentId,
            FacultyStatus status,
            String q,
            Pageable pageable
    ) {
        Specification<Faculty> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (departmentId != null) {
                predicates.add(cb.equal(root.get("departmentId"), departmentId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (q != null && !q.isBlank()) {
                String pattern = "%" + q.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("employeeCode")), pattern),
                        cb.like(cb.lower(root.get("fullName")), pattern),
                        cb.like(cb.lower(root.get("email")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Faculty> page = facultyRepository.findAll(spec, pageable);
        List<FacultyResponse> content = page.getContent().stream().map(FacultyResponse::from).toList();
        return new ApiPageResponse<>(content, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages(), page.isLast());
    }

    @Transactional(readOnly = true)
    public FacultyResponse getById(Long id, Long callerAuthUserId, boolean isAdmin) {
        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found with id: " + id));
        if (!isAdmin && !faculty.getAuthUserId().equals(callerAuthUserId)) {
            throw new AccessDeniedException("You do not have permission to view this faculty profile");
        }
        return FacultyResponse.from(faculty);
    }

    @Transactional
    public FacultyResponse createFaculty(CreateFacultyRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        if (facultyRepository.existsByAuthUserId(request.authUserId())) {
            throw new ConflictException("Faculty already exists for authUserId: " + request.authUserId());
        }
        if (facultyRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("Faculty email already exists: " + normalizedEmail);
        }
        String code = (request.employeeCode() != null && !request.employeeCode().isBlank())
                ? request.employeeCode().trim().toUpperCase(Locale.ROOT)
                : FacultyEventListener.generateEmployeeCode(request.authUserId());
        if (facultyRepository.existsByEmployeeCode(code)) {
            throw new ConflictException("Employee code already exists: " + code);
        }

        Faculty faculty = new Faculty();
        faculty.setAuthUserId(request.authUserId());
        faculty.setEmployeeCode(code);
        faculty.setFullName(request.fullName().trim());
        faculty.setEmail(normalizedEmail);
        faculty.setDepartmentId(request.departmentId());
        faculty.setDesignation(request.designation());
        faculty.setJoiningDate(request.joiningDate());
        faculty.setStatus(FacultyStatus.ACTIVE);

        return FacultyResponse.from(facultyRepository.save(faculty));
    }

    @Transactional
    public FacultyResponse updateFaculty(Long id, UpdateFacultyRequest request) {
        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found with id: " + id));
        if (request.fullName() != null && !request.fullName().isBlank()) faculty.setFullName(request.fullName().trim());
        if (request.departmentId() != null) faculty.setDepartmentId(request.departmentId());
        if (request.designation() != null) faculty.setDesignation(request.designation());
        if (request.joiningDate() != null) faculty.setJoiningDate(request.joiningDate());
        if (request.status() != null) faculty.setStatus(request.status());
        return FacultyResponse.from(facultyRepository.save(faculty));
    }

    @Transactional
    public void deactivateFaculty(Long id) {
        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found with id: " + id));
        faculty.setStatus(FacultyStatus.INACTIVE);
        facultyRepository.save(faculty);
    }

    @Transactional
    public FacultyAssignmentResponse assignOffering(Long facultyId, AssignOfferingRequest request) {
        Faculty faculty = facultyRepository.findById(facultyId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found with id: " + facultyId));
        if (faculty.getStatus() != FacultyStatus.ACTIVE) {
            throw new BusinessRuleException("Only ACTIVE faculty can be assigned to offerings", HttpStatus.UNPROCESSABLE_ENTITY);
        }
        if (assignmentRepository.existsByFacultyIdAndOfferingId(facultyId, request.offeringId())) {
            throw new ConflictException("Faculty is already assigned to offeringId: " + request.offeringId());
        }

        OfferingSummaryDto offering = courseClient.getOfferingById(request.offeringId());
        String term = (request.academicTerm() != null && !request.academicTerm().isBlank())
                ? request.academicTerm().trim()
                : offering.academicTerm();

        FacultyAssignment assignment = new FacultyAssignment();
        assignment.setFaculty(faculty);
        assignment.setOfferingId(request.offeringId());
        assignment.setAcademicTerm(term);
        FacultyAssignment saved = assignmentRepository.save(assignment);

        return new FacultyAssignmentResponse(
                saved.getId(),
                faculty.getId(),
                saved.getOfferingId(),
                saved.getAcademicTerm(),
                saved.getAssignedAt(),
                offering
        );
    }

    @Transactional
    public void unassignOffering(Long facultyId, Long offeringId) {
        FacultyAssignment assignment = assignmentRepository.findByFacultyIdAndOfferingId(facultyId, offeringId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found for facultyId=" + facultyId + ", offeringId=" + offeringId));
        assignmentRepository.delete(assignment);
    }

    @Transactional(readOnly = true)
    public AssignmentCheckResponse checkAssignment(Long offeringId, Long authUserId) {
        Optional<Faculty> faculty = facultyRepository.findByAuthUserId(authUserId);
        if (faculty.isEmpty()) {
            return new AssignmentCheckResponse(false, null);
        }
        boolean assigned = assignmentRepository.existsByOfferingIdAndFacultyAuthUserId(offeringId, authUserId);
        return new AssignmentCheckResponse(assigned, faculty.get().getId());
    }

    public static boolean isAdmin(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> RoleConstants.ROLE_ADMIN.equals(a.getAuthority()));
    }
}

