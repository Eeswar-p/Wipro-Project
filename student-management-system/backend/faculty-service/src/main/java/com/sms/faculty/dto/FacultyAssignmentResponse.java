package com.sms.faculty.dto;

import java.time.Instant;

public record FacultyAssignmentResponse(
        Long id,
        Long facultyId,
        Long offeringId,
        String academicTerm,
        Instant assignedAt,
        OfferingSummaryDto offering
) {
}

