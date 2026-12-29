package com.sms.result.dto;

import com.sms.result.entity.ResultOutcome;
import com.sms.result.entity.SemesterSummary;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record SemesterSummaryResponse(
        Long id,
        Long studentId,
        int semester,
        String academicTerm,
        int totalCredits,
        int earnedCredits,
        BigDecimal sgpa,
        BigDecimal cgpa,
        ResultOutcome resultStatus,
        Instant publishedAt,
        List<ExamResultResponse> courses
) {
    public static SemesterSummaryResponse from(SemesterSummary s, List<ExamResultResponse> courses) {
        return new SemesterSummaryResponse(
                s.getId(),
                s.getStudentId(),
                s.getSemester(),
                s.getAcademicTerm(),
                s.getTotalCredits(),
                s.getEarnedCredits(),
                s.getSgpa(),
                s.getCgpa(),
                s.getResultStatus(),
                s.getPublishedAt(),
                courses
        );
    }
}

