package com.sms.course.dto;

import jakarta.validation.constraints.NotNull;

public record EnrollRequest(
        @NotNull(message = "offeringId is required")
        Long offeringId,
        Long studentId
) {
}

