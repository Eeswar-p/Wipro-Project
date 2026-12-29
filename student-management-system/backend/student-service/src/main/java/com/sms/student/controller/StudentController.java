package com.sms.student.controller;

import com.sms.common.dto.ApiPageResponse;
import com.sms.student.dto.AdminUpdateStudentRequest;
import com.sms.student.dto.CreateStudentRequest;
import com.sms.student.dto.StudentResponse;
import com.sms.student.dto.UpdateStudentContactRequest;
import com.sms.student.entity.AcademicStatus;
import com.sms.student.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/me")
    public ResponseEntity<StudentResponse> getMe(Authentication authentication) {
        return ResponseEntity.ok(studentService.getMyProfile(extractAuthUserId(authentication)));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentResponse> updateMe(
            Authentication authentication,
            @Valid @RequestBody UpdateStudentContactRequest request
    ) {
        return ResponseEntity.ok(studentService.updateMyContact(extractAuthUserId(authentication), request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('FACULTY', 'ADMIN')")
    public ResponseEntity<ApiPageResponse<StudentResponse>> listStudents(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Integer batchYear,
            @RequestParam(required = false) Integer semester,
            @RequestParam(required = false) AcademicStatus status,
            @RequestParam(required = false) String q,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(studentService.listStudents(departmentId, batchYear, semester, status, q, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentResponse> getById(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(studentService.getById(
                id,
                extractAuthUserId(authentication),
                StudentService.isAdminOrFaculty(authentication)
        ));
    }

    @GetMapping("/by-auth-user/{authUserId}")
    public ResponseEntity<StudentResponse> getByAuthUserId(
            @PathVariable Long authUserId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(studentService.getByAuthUserId(
                authUserId,
                extractAuthUserId(authentication),
                StudentService.isAdminOrFaculty(authentication)
        ));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StudentResponse> createStudent(@Valid @RequestBody CreateStudentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.createStudent(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StudentResponse> adminUpdate(
            @PathVariable Long id,
            @Valid @RequestBody AdminUpdateStudentRequest request
    ) {
        return ResponseEntity.ok(studentService.adminUpdate(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> withdrawStudent(@PathVariable Long id) {
        studentService.withdrawStudent(id);
        return ResponseEntity.noContent().build();
    }

    private Long extractAuthUserId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            return Long.valueOf(jwt.getSubject());
        }
        throw new IllegalStateException("Authenticated JWT principal is missing");
    }
}

