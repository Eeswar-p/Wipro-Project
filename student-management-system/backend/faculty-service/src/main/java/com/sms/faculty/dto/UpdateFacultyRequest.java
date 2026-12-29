package com.sms.faculty.dto;

import com.sms.faculty.entity.FacultyStatus;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record UpdateFacultyRequest(
        @Size(max = 150) String fullName,
        Long departmentId,
        @Size(max = 100) String designation,
        LocalDate joiningDate,
        FacultyStatus status
) {
}

