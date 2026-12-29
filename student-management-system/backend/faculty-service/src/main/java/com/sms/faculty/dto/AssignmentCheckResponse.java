package com.sms.faculty.dto;

public record AssignmentCheckResponse(
        boolean assigned,
        Long facultyId
) {
}

