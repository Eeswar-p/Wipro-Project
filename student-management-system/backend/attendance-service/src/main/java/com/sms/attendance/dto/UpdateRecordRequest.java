package com.sms.attendance.dto;

import com.sms.attendance.entity.AttendanceStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateRecordRequest(
        @NotNull(message = "status is required") AttendanceStatus status,
        @Size(max = 255) String remarks
) {
}

