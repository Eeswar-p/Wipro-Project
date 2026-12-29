package com.sms.attendance.dto;

import com.sms.attendance.entity.AttendanceStatus;
import java.time.LocalDate;
import java.util.List;

public record OfferingAttendanceOverviewResponse(
        Long offeringId,
        List<SessionResponse> sessions,
        List<StudentStat> studentStats
) {
    public record StudentStat(
            Long studentId,
            long attended,
            long total,
            double percentage,
            boolean belowThreshold
    ) {
    }

    public record HistoryItem(
            Long recordId,
            Long sessionId,
            LocalDate sessionDate,
            String slot,
            String topic,
            AttendanceStatus status,
            String remarks
    ) {
    }
}

