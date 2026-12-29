package com.sms.course.controller;

import com.sms.course.dto.OfferingRequest;
import com.sms.course.dto.OfferingResponse;
import com.sms.course.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/offerings")
public class OfferingController {

    private final CourseService courseService;

    public OfferingController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public ResponseEntity<List<OfferingResponse>> listOfferings(
            @RequestParam(required = false) Integer semester,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String academicTerm,
            @RequestParam(required = false) Boolean enrollmentOpen,
            @RequestParam(required = false) String ids
    ) {
        return ResponseEntity.ok(courseService.listOfferings(semester, departmentId, academicTerm, enrollmentOpen, ids));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OfferingResponse> getOffering(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.getOffering(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OfferingResponse> createOffering(@Valid @RequestBody OfferingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(courseService.createOffering(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OfferingResponse> updateOffering(
            @PathVariable Long id,
            @Valid @RequestBody OfferingRequest request
    ) {
        return ResponseEntity.ok(courseService.updateOffering(id, request));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OfferingResponse> updateOfferingStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> body
    ) {
        boolean open = Boolean.TRUE.equals(body.get("enrollmentOpen"));
        return ResponseEntity.ok(courseService.updateOfferingStatus(id, open));
    }
}

