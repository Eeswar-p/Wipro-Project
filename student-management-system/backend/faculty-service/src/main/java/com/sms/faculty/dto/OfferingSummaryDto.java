package com.sms.faculty.dto;

public record OfferingSummaryDto(
        Long id,
        Long courseId,
        String courseCode,
        String courseTitle,
        String academicTerm,
        String section,
        int maxSeats,
        int enrolledCount,
        boolean enrollmentOpen
) {
}

