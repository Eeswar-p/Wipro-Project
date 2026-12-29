package com.sms.course.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OfferingRequest(
        @NotNull Long courseId,
        @NotBlank @Size(max = 50) String academicTerm,
        @Size(max = 10) String section,
        @Min(1) int maxSeats,
        Boolean enrollmentOpen
) {
}

