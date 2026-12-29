package com.sms.faculty.dto;

import com.sms.faculty.entity.Faculty;
import com.sms.faculty.entity.FacultyStatus;
import java.time.Instant;
import java.time.LocalDate;

public record FacultyResponse(
        Long id,
        Long authUserId,
        String employeeCode,
        String fullName,
        String email,
        Long departmentId,
        String designation,
        LocalDate joiningDate,
        FacultyStatus status,
        Instant createdAt,
        Instant updatedAt
) {
    public static FacultyResponse from(Faculty faculty) {
        return new FacultyResponse(
                faculty.getId(),
                faculty.getAuthUserId(),
                faculty.getEmployeeCode(),
                faculty.getFullName(),
                faculty.getEmail(),
                faculty.getDepartmentId(),
                faculty.getDesignation(),
                faculty.getJoiningDate(),
                faculty.getStatus(),
                faculty.getCreatedAt(),
                faculty.getUpdatedAt()
        );
    }
}

