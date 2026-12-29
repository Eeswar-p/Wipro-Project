package com.sms.result.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record TranscriptResponse(
        Long studentId,
        BigDecimal cgpa,
        List<SemesterSummaryResponse> semesters,
        List<ExamResultResponse> results
) {
    public record DepartmentSummaryResponse(
            Long departmentId,
            String academicTerm,
            Integer semester,
            long studentCount,
            long passCount,
            long failCount,
            double passPercentage,
            BigDecimal averageSgpa,
            BigDecimal highestSgpa,
            Map<String, Long> gradeDistribution
    ) {
    }
}

