package com.sms.attendance.dto;

import java.util.List;

public record StudentAttendanceSummaryResponse(
        Long studentId,
        long totalAttended,
        long totalSessions,
        double overallPercentage,
        double threshold,
        List<OfferingBreakdown> offerings
) {
    public record OfferingBreakdown(
            Long offeringId,
            String courseCode,
            String courseTitle,
            long attended,
            long total,
            double percentage,
            boolean belowThreshold
    ) {
    }
}

