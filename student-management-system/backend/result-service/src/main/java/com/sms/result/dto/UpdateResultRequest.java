package com.sms.result.dto;

import java.math.BigDecimal;

public record UpdateResultRequest(
        BigDecimal internalMarks,
        BigDecimal externalMarks
) {
}

