package com.sms.course.controller;

import com.sms.course.dto.EnrollRequest;
import com.sms.course.dto.EnrollmentResponse;
import com.sms.course.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<EnrollmentResponse> enroll(
            @Valid @RequestBody EnrollRequest request,
            Authentication authentication
    ) {
        EnrollmentResponse response = enrollmentService.enroll(
                request,
                extractAuthUserId(authentication),
                EnrollmentService.isAdmin(authentication)
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<Void> dropEnrollment(
            @PathVariable Long id,
            Authentication authentication
    ) {
        enrollmentService.dropEnrollment(
                id,
                extractAuthUserId(authentication),
                EnrollmentService.isAdmin(authentication)
        );
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<EnrollmentResponse>> getStudentEnrollments(
            @PathVariable Long studentId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(enrollmentService.getStudentEnrollments(
                studentId,
                extractAuthUserId(authentication),
                EnrollmentService.isAdminOrFaculty(authentication)
        ));
    }

    @GetMapping("/offering/{offeringId}")
    @PreAuthorize("hasAnyRole('FACULTY', 'ADMIN')")
    public ResponseEntity<List<EnrollmentResponse>> getOfferingRoster(@PathVariable Long offeringId) {
        return ResponseEntity.ok(enrollmentService.getOfferingRoster(offeringId));
    }

    private Long extractAuthUserId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            return Long.valueOf(jwt.getSubject());
        }
        throw new IllegalStateException("Authenticated JWT principal is missing");
    }
}

