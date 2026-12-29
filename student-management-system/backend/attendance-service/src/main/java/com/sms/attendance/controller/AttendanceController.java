package com.sms.attendance.controller;

import com.sms.attendance.dto.*;
import com.sms.attendance.service.AttendanceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/sessions")
    @PreAuthorize("hasAnyRole('FACULTY', 'ADMIN')")
    public ResponseEntity<SessionResponse> createSession(
            @Valid @RequestBody CreateSessionRequest request,
            Authentication authentication
    ) {
        SessionResponse response = attendanceService.createSession(
                request,
                extractAuthUserId(authentication),
                AttendanceService.isAdmin(authentication)
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/records/{recordId}")
    @PreAuthorize("hasAnyRole('FACULTY', 'ADMIN')")
    public ResponseEntity<SessionResponse.RecordDto> updateRecord(
            @PathVariable Long recordId,
            @Valid @RequestBody UpdateRecordRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(attendanceService.updateRecord(
                recordId,
                request,
                extractAuthUserId(authentication),
                AttendanceService.isAdmin(authentication)
        ));
    }

    @GetMapping("/sessions/{sessionId}")
    @PreAuthorize("hasAnyRole('FACULTY', 'ADMIN')")
    public ResponseEntity<SessionResponse> getSession(
            @PathVariable Long sessionId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(attendanceService.getSession(
                sessionId,
                extractAuthUserId(authentication),
                AttendanceService.isAdmin(authentication)
        ));
    }

    @GetMapping("/offering/{offeringId}")
    @PreAuthorize("hasAnyRole('FACULTY', 'ADMIN')")
    public ResponseEntity<OfferingAttendanceOverviewResponse> getOfferingOverview(
            @PathVariable Long offeringId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(attendanceService.getOfferingOverview(
                offeringId,
                extractAuthUserId(authentication),
                AttendanceService.isAdmin(authentication)
        ));
    }

    @GetMapping("/me/summary")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentAttendanceSummaryResponse> getMySummary() {
        return ResponseEntity.ok(attendanceService.getMySummary());
    }

    @GetMapping("/student/{studentId}/summary")
    public ResponseEntity<StudentAttendanceSummaryResponse> getStudentSummary(
            @PathVariable Long studentId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(attendanceService.getStudentSummary(
                studentId,
                extractAuthUserId(authentication),
                AttendanceService.isAdminOrFaculty(authentication)
        ));
    }

    @GetMapping("/student/{studentId}/offering/{offeringId}")
    public ResponseEntity<List<OfferingAttendanceOverviewResponse.HistoryItem>> getStudentOfferingHistory(
            @PathVariable Long studentId,
            @PathVariable Long offeringId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(attendanceService.getStudentOfferingHistory(
                studentId,
                offeringId,
                AttendanceService.isAdminOrFaculty(authentication)
        ));
    }

    private Long extractAuthUserId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            return Long.valueOf(jwt.getSubject());
        }
        throw new IllegalStateException("Authenticated JWT principal is missing");
    }
}

