package com.sms.faculty.controller;

import com.sms.common.dto.ApiPageResponse;
import com.sms.faculty.dto.*;
import com.sms.faculty.entity.FacultyStatus;
import com.sms.faculty.service.FacultyService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/faculty")
public class FacultyController {

    private final FacultyService facultyService;

    public FacultyController(FacultyService facultyService) {
        this.facultyService = facultyService;
    }

    @GetMapping("/me")
    public ResponseEntity<FacultyResponse> getMe(Authentication authentication) {
        return ResponseEntity.ok(facultyService.getMyProfile(extractAuthUserId(authentication)));
    }

    @GetMapping("/me/courses")
    @PreAuthorize("hasRole('FACULTY')")
    public ResponseEntity<List<FacultyAssignmentResponse>> getMyCourses(Authentication authentication) {
        return ResponseEntity.ok(facultyService.getMyAssignedCourses(extractAuthUserId(authentication)));
    }

    @GetMapping
    public ResponseEntity<ApiPageResponse<FacultyResponse>> listFaculty(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) FacultyStatus status,
            @RequestParam(required = false) String q,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(facultyService.listFaculty(departmentId, status, q, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FacultyResponse> getById(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(facultyService.getById(id, extractAuthUserId(authentication), FacultyService.isAdmin(authentication)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FacultyResponse> createFaculty(@Valid @RequestBody CreateFacultyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(facultyService.createFaculty(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FacultyResponse> updateFaculty(
            @PathVariable Long id,
            @Valid @RequestBody UpdateFacultyRequest request
    ) {
        return ResponseEntity.ok(facultyService.updateFaculty(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deactivateFaculty(@PathVariable Long id) {
        facultyService.deactivateFaculty(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/assignments")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FacultyAssignmentResponse> assignOffering(
            @PathVariable Long id,
            @Valid @RequestBody AssignOfferingRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(facultyService.assignOffering(id, request));
    }

    @DeleteMapping("/{id}/assignments/{offeringId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> unassignOffering(@PathVariable Long id, @PathVariable Long offeringId) {
        facultyService.unassignOffering(id, offeringId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/assignments/check")
    public ResponseEntity<AssignmentCheckResponse> checkAssignment(
            @RequestParam Long offeringId,
            @RequestParam Long authUserId
    ) {
        return ResponseEntity.ok(facultyService.checkAssignment(offeringId, authUserId));
    }

    private Long extractAuthUserId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            return Long.valueOf(jwt.getSubject());
        }
        throw new IllegalStateException("Authenticated JWT principal is missing");
    }
}

