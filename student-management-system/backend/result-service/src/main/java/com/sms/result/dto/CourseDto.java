package com.sms.result.dto;

public record CourseDto(
        Long id,
        Long departmentId,
        String code,
        String title,
        int credits,
        int semester
) {
}

