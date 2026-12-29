package com.sms.course.dto;

import com.sms.course.entity.Enrollment;
import com.sms.course.entity.EnrollmentStatus;
import java.time.Instant;

public record EnrollmentResponse(
        Long id,
        Long studentId,
        Long authUserId,
        Long offeringId,
        String courseCode,
        String courseTitle,
        String academicTerm,
        EnrollmentStatus status,
        Instant enrolledAt,
        Instant droppedAt
) {
    public static EnrollmentResponse from(Enrollment enrollment) {
        return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getStudentId(),
                enrollment.getAuthUserId(),
                enrollment.getOffering().getId(),
                enrollment.getOffering().getCourse().getCode(),
                enrollment.getOffering().getCourse().getTitle(),
                enrollment.getOffering().getAcademicTerm(),
                enrollment.getStatus(),
                enrollment.getEnrolledAt(),
                enrollment.getDroppedAt()
        );
    }
}

