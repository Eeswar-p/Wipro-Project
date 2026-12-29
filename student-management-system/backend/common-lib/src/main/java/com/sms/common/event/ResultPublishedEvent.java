package com.sms.common.event;

import java.math.BigDecimal;

public record ResultPublishedEvent(
        Long studentId,
        Long authUserId,
        String academicTerm,
        int semester,
        BigDecimal sgpa,
        BigDecimal cgpa,
        int resultCount
) {
}
