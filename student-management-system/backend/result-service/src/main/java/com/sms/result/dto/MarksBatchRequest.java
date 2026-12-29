package com.sms.result.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

public record MarksBatchRequest(
        @NotNull(message = "offeringId is required") Long offeringId,
        @NotEmpty(message = "entries must not be empty") @Valid List<MarkEntry> entries
) {
    public record MarkEntry(
            @NotNull(message = "studentId is required") Long studentId,
            @NotNull(message = "marks is required") BigDecimal marks
    ) {
    }
}

