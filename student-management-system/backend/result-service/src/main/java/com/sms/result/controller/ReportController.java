package com.sms.result.controller;

import com.sms.result.dto.TranscriptResponse;
import com.sms.result.service.ResultService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ResultService resultService;

    public ReportController(ResultService resultService) {
        this.resultService = resultService;
    }

    @GetMapping("/department/{deptId}/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<TranscriptResponse.DepartmentSummaryResponse> getDepartmentSummary(
            @PathVariable Long deptId,
            @RequestParam(required = false) String academicTerm,
            @RequestParam(required = false) Integer semester
    ) {
        return ResponseEntity.ok(resultService.getDepartmentSummary(deptId, academicTerm, semester));
    }
}

