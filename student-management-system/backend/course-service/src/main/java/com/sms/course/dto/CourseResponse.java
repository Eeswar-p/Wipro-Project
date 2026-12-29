package com.sms.course.dto;

import com.sms.course.entity.Course;
import java.time.Instant;

public record CourseResponse(
        Long id,
        Long departmentId,
        String departmentCode,
        String code,
        String title,
        int credits,
        int semester,
        String description,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
    public static CourseResponse from(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getDepartment().getId(),
                course.getDepartment().getCode(),
                course.getCode(),
                course.getTitle(),
                course.getCredits(),
                course.getSemester(),
                course.getDescription(),
                course.isActive(),
                course.getCreatedAt(),
                course.getUpdatedAt()
        );
    }
}

