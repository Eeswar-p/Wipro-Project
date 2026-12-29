package com.sms.attendance.dto;

public record StudentDto(
        Long id,
        Long authUserId,
        String rollNumber,
        String fullName,
        String email
) {
}

