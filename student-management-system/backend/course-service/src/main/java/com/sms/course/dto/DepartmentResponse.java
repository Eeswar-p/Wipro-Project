package com.sms.course.dto;

import com.sms.course.entity.Department;
import java.time.Instant;

public record DepartmentResponse(
        Long id,
        String code,
        String name,
        Long hodFacultyId,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
    public static DepartmentResponse from(Department dept) {
        return new DepartmentResponse(
                dept.getId(),
                dept.getCode(),
                dept.getName(),
                dept.getHodFacultyId(),
                dept.isActive(),
                dept.getCreatedAt(),
                dept.getUpdatedAt()
        );
    }
}

