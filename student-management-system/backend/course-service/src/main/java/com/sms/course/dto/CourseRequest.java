package com.sms.course.dto;

import jakarta.validation.constraints.*;

public record CourseRequest(
        @NotNull Long departmentId,
        @NotBlank @Size(max = 30) String code,
        @NotBlank @Size(max = 200) String title,
        @Min(1) @Max(6) int credits,
        @Min(1) @Max(10) int semester,
        @Size(max = 1000) String description
) {
}

