package com.sms.attendance.dto;

import com.sms.attendance.entity.AttendanceRecord;
import com.sms.attendance.entity.AttendanceSession;
import com.sms.attendance.entity.AttendanceStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record SessionResponse(
        Long id,
        Long offeringId,
        Long facultyId,
        LocalDate sessionDate,
        String slot,
        String topic,
        Instant createdAt,
        List<RecordDto> records
) {
    public record RecordDto(
            Long id,
            Long studentId,
            Long authUserId,
            AttendanceStatus status,
            String remarks,
            Instant markedAt,
            Instant updatedAt
    ) {
        public static RecordDto from(AttendanceRecord r) {
            return new RecordDto(r.getId(), r.getStudentId(), r.getAuthUserId(), r.getStatus(), r.getRemarks(), r.getMarkedAt(), r.getUpdatedAt());
        }
    }

    public static SessionResponse from(AttendanceSession s, List<AttendanceRecord> records) {
        return new SessionResponse(
                s.getId(),
                s.getOfferingId(),
                s.getFacultyId(),
                s.getSessionDate(),
                s.getSlot(),
                s.getTopic(),
                s.getCreatedAt(),
                records.stream().map(RecordDto::from).toList()
        );
    }
}

