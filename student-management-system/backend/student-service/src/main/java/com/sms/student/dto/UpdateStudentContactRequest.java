package com.sms.student.dto;

import jakarta.validation.constraints.Size;

public record UpdateStudentContactRequest(
        @Size(max = 150, message = "Guardian name must not exceed 150 characters")
        String guardianName,

        @Size(max = 30, message = "Guardian phone must not exceed 30 characters")
        String guardianPhone
) {
}

