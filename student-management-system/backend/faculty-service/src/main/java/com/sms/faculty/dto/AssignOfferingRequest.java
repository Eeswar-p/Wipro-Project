package com.sms.faculty.dto;

import jakarta.validation.constraints.NotNull;

public record AssignOfferingRequest(
        @NotNull(message = "offeringId is required")
        Long offeringId,
        String academicTerm
) {
}

