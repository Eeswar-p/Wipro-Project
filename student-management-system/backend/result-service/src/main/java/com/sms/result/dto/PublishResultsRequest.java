package com.sms.result.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PublishResultsRequest(
        @NotBlank(message = "academicTerm is required") String academicTerm,
        @NotNull @Min(1) @Max(10) Integer semester,
        Long offeringId
) {
}

