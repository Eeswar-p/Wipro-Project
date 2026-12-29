package com.sms.student.service;

import com.sms.common.constant.RoleConstants;
import com.sms.common.dto.ApiPageResponse;
import com.sms.common.exception.ConflictException;
import com.sms.common.exception.ResourceNotFoundException;
import com.sms.student.dto.AdminUpdateStudentRequest;
import com.sms.student.dto.CreateStudentRequest;
import com.sms.student.dto.StudentResponse;
import com.sms.student.dto.UpdateStudentContactRequest;
import com.sms.student.entity.AcademicStatus;
import com.sms.student.entity.Student;
import com.sms.student.kafka.StudentEventListener;
import com.sms.student.repository.StudentRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public StudentResponse getMyProfile(Long authUserId) {
        Student student = studentRepository.findByAuthUserId(authUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        return StudentResponse.from(student);
    }

    @Transactional
    public StudentResponse updateMyContact(Long authUserId, UpdateStudentContactRequest request) {
        Student student = studentRepository.findByAuthUserId(authUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        student.setGuardianName(request.guardianName());
        student.setGuardianPhone(request.guardianPhone());
        return StudentResponse.from(studentRepository.save(student));
    }

    @Transactional(readOnly = true)
    public ApiPageResponse<StudentResponse> listStudents(
            Long departmentId,
            Integer batchYear,
            Integer semester,
            AcademicStatus status,
            String q,
            Pageable pageable
    ) {
        Specification<Student> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (departmentId != null) {
                predicates.add(cb.equal(root.get("departmentId"), departmentId));
            }
            if (batchYear != null) {
                predicates.add(cb.equal(root.get("batchYear"), batchYear));
            }
            if (semester != null) {
                predicates.add(cb.equal(root.get("currentSemester"), semester));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("academicStatus"), status));
            }
            if (q != null && !q.isBlank()) {
                String pattern = "%" + q.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("rollNumber")), pattern),
                        cb.like(cb.lower(root.get("fullName")), pattern),
                        cb.like(cb.lower(root.get("email")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Student> page = studentRepository.findAll(spec, pageable);
        List<StudentResponse> content = page.getContent().stream().map(StudentResponse::from).toList();
        return new ApiPageResponse<>(content, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages(), page.isLast());
    }

    @Transactional(readOnly = true)
    public StudentResponse getById(Long id, Long callerAuthUserId, boolean isAdminOrFaculty) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        if (!isAdminOrFaculty && !student.getAuthUserId().equals(callerAuthUserId)) {
            throw new AccessDeniedException("You do not have permission to view this student");
        }
        return StudentResponse.from(student);
    }

    @Transactional(readOnly = true)
    public StudentResponse getByAuthUserId(Long authUserId, Long callerAuthUserId, boolean isAdminOrFaculty) {
        if (!isAdminOrFaculty && !authUserId.equals(callerAuthUserId)) {
            throw new AccessDeniedException("You do not have permission to view this student");
        }
        Student student = studentRepository.findByAuthUserId(authUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found for authUserId: " + authUserId));
        return StudentResponse.from(student);
    }

    @Transactional
    public StudentResponse createStudent(CreateStudentRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        if (studentRepository.existsByAuthUserId(request.authUserId())) {
            throw new ConflictException("Student already exists for authUserId: " + request.authUserId());
        }
        if (studentRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("Student email already exists: " + normalizedEmail);
        }
        String rollNumber = (request.rollNumber() != null && !request.rollNumber().isBlank())
                ? request.rollNumber().trim().toUpperCase(Locale.ROOT)
                : StudentEventListener.generateRollNumber(request.batchYear(), request.departmentId(), request.authUserId());
        if (studentRepository.existsByRollNumber(rollNumber)) {
            throw new ConflictException("Roll number already exists: " + rollNumber);
        }

        Student student = new Student();
        student.setAuthUserId(request.authUserId());
        student.setRollNumber(rollNumber);
        student.setFullName(request.fullName().trim());
        student.setEmail(normalizedEmail);
        student.setDepartmentId(request.departmentId());
        student.setBatchYear(request.batchYear());
        student.setCurrentSemester(request.currentSemester() != null ? request.currentSemester() : 1);
        student.setAdvisorFacultyId(request.advisorFacultyId());
        student.setGuardianName(request.guardianName());
        student.setGuardianPhone(request.guardianPhone());
        student.setAcademicStatus(AcademicStatus.ACTIVE);

        return StudentResponse.from(studentRepository.save(student));
    }

    @Transactional
    public StudentResponse adminUpdate(Long id, AdminUpdateStudentRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        if (request.departmentId() != null) student.setDepartmentId(request.departmentId());
        if (request.batchYear() != null) student.setBatchYear(request.batchYear());
        if (request.currentSemester() != null) student.setCurrentSemester(request.currentSemester());
        if (request.advisorFacultyId() != null) student.setAdvisorFacultyId(request.advisorFacultyId());
        if (request.academicStatus() != null) student.setAcademicStatus(request.academicStatus());
        if (request.guardianName() != null) student.setGuardianName(request.guardianName());
        if (request.guardianPhone() != null) student.setGuardianPhone(request.guardianPhone());
        return StudentResponse.from(studentRepository.save(student));
    }

    @Transactional
    public void withdrawStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        student.setAcademicStatus(AcademicStatus.WITHDRAWN);
        studentRepository.save(student);
    }

    public static boolean isAdminOrFaculty(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> RoleConstants.ROLE_ADMIN.equals(a.getAuthority())
                        || RoleConstants.ROLE_FACULTY.equals(a.getAuthority()));
    }
}

