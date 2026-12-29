package com.sms.attendance.dto;

public record EnrollmentDto(
        Long id,
        Long studentId,
        Long authUserId,
        Long offeringId,
        String status
) {
}

