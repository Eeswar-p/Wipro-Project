package com.sms.attendance.dto;

import com.sms.attendance.entity.AttendanceStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

public record CreateSessionRequest(
        @NotNull(message = "offeringId is required") Long offeringId,
        Long facultyId,
        @NotNull(message = "sessionDate is required") LocalDate sessionDate,
        @Size(max = 50) String slot,
        @Size(max = 255) String topic,
        @NotEmpty(message = "records must not be empty") @Valid List<RecordEntry> records
) {
    public record RecordEntry(
            @NotNull(message = "studentId is required") Long studentId,
            @NotNull(message = "status is required") AttendanceStatus status,
            @Size(max = 255) String remarks
    ) {
    }
}

