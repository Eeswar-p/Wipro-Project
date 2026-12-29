package com.sms.common.event;

public record AttendanceLowEvent(
        Long studentId,
        Long authUserId,
        Long offeringId,
        String courseCode,
        String courseTitle,
        long attended,
        long total,
        double percentage,
        double threshold
) {
}
