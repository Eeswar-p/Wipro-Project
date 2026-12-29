package com.sms.result.dto;

public record EnrollmentDto(
        Long id,
        Long studentId,
        Long authUserId,
        Long offeringId,
        String status
) {
}

