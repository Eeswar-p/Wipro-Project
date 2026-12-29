package com.sms.result.controller;

import com.sms.result.dto.*;
import com.sms.result.service.ResultService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/results")
public class ResultController {

    private final ResultService resultService;

    public ResultController(ResultService resultService) {
        this.resultService = resultService;
    }

    @PostMapping("/internal")
    @PreAuthorize("hasAnyRole('FACULTY', 'ADMIN')")
    public ResponseEntity<List<ExamResultResponse>> enterInternalMarks(
            @Valid @RequestBody MarksBatchRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(resultService.enterInternalMarks(
                request, extractAuthUserId(authentication), ResultService.isAdmin(authentication)
        ));
    }

    @PostMapping("/external")
    @PreAuthorize("hasAnyRole('FACULTY', 'ADMIN')")
    public ResponseEntity<List<ExamResultResponse>> enterExternalMarks(
            @Valid @RequestBody MarksBatchRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(resultService.enterExternalMarks(
                request, extractAuthUserId(authentication), ResultService.isAdmin(authentication)
        ));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('FACULTY', 'ADMIN')")
    public ResponseEntity<ExamResultResponse> updateDraftResult(
            @PathVariable Long id,
            @Valid @RequestBody UpdateResultRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(resultService.updateDraftResult(
                id, request, extractAuthUserId(authentication), ResultService.isAdmin(authentication)
        ));
    }

    @PostMapping("/publish")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SemesterSummaryResponse>> publishResults(
            @Valid @RequestBody PublishResultsRequest request
    ) {
        return ResponseEntity.ok(resultService.publishResults(request));
    }

    @GetMapping("/me/semester/{sem}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<ExamResultResponse>> getMySemesterResults(@PathVariable int sem) {
        return ResponseEntity.ok(resultService.getMySemesterResults(sem));
    }

    @GetMapping("/me/transcript")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<TranscriptResponse> getMyTranscript() {
        return ResponseEntity.ok(resultService.getMyTranscript());
    }

    @GetMapping("/student/{studentId}/semester/{sem}")
    public ResponseEntity<List<ExamResultResponse>> getStudentSemesterResults(
            @PathVariable Long studentId,
            @PathVariable int sem,
            Authentication authentication
    ) {
        return ResponseEntity.ok(resultService.getStudentSemesterResults(
                studentId,
                sem,
                extractAuthUserId(authentication),
                ResultService.isAdmin(authentication),
                ResultService.isFaculty(authentication)
        ));
    }

    @GetMapping("/student/{studentId}/transcript")
    public ResponseEntity<TranscriptResponse> getStudentTranscript(
            @PathVariable Long studentId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(resultService.getStudentTranscript(
                studentId,
                extractAuthUserId(authentication),
                ResultService.isAdmin(authentication),
                ResultService.isFaculty(authentication)
        ));
    }

    @GetMapping("/offering/{offeringId}")
    @PreAuthorize("hasAnyRole('FACULTY', 'ADMIN')")
    public ResponseEntity<List<ExamResultResponse>> getOfferingResults(
            @PathVariable Long offeringId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(resultService.getOfferingResults(
                offeringId, extractAuthUserId(authentication), ResultService.isAdmin(authentication)
        ));
    }

    private Long extractAuthUserId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            return Long.valueOf(jwt.getSubject());
        }
        throw new IllegalStateException("Authenticated JWT principal is missing");
    }
}

