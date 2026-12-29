package com.sms.faculty.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CreateFacultyRequest(
        @NotNull(message = "authUserId is required")
        Long authUserId,

        @Size(max = 50)
        String employeeCode,

        @NotBlank(message = "Full name is required")
        @Size(max = 150)
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        String email,

        Long departmentId,
        String designation,
        LocalDate joiningDate
) {
}

