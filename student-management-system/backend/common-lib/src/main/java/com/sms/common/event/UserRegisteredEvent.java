package com.sms.common.event;

public record UserRegisteredEvent(
        Long authUserId,
        String email,
        String fullName,
        String phone,
        String role,
        Long departmentId,
        Integer batchYear
) {
}
