package com.sms.attendance.dto;

public record OfferingDto(
        Long id,
        Long courseId,
        String courseCode,
        String courseTitle,
        String academicTerm,
        String section
) {
}

