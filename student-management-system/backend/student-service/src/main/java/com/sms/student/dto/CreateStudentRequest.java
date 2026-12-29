package com.sms.student.dto;

import jakarta.validation.constraints.*;

public record CreateStudentRequest(
        @NotNull(message = "authUserId is required")
        Long authUserId,

        @Size(max = 50)
        String rollNumber,

        @NotBlank(message = "Full name is required")
        @Size(max = 150)
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        String email,

        Long departmentId,
        Integer batchYear,

        @Min(1)
        @Max(10)
        Integer currentSemester,

        Long advisorFacultyId,
        String guardianName,
        String guardianPhone
) {
}

