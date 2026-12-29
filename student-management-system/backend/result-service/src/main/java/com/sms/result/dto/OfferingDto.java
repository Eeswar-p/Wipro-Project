package com.sms.result.dto;

public record OfferingDto(
        Long id,
        Long courseId,
        String courseCode,
        String courseTitle,
        String academicTerm,
        String section
) {
}

