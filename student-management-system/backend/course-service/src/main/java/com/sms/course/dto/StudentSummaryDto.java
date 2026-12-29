package com.sms.course.dto;

public record StudentSummaryDto(
        Long id,
        Long authUserId,
        String rollNumber,
        String fullName,
        String email,
        String academicStatus
) {
}

