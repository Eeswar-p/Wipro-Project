package com.sms.course.dto;

import com.sms.course.entity.CourseOffering;

public record OfferingResponse(
        Long id,
        Long courseId,
        String courseCode,
        String courseTitle,
        String academicTerm,
        String section,
        int maxSeats,
        int enrolledCount,
        boolean enrollmentOpen
) {
    public static OfferingResponse from(CourseOffering offering) {
        return new OfferingResponse(
                offering.getId(),
                offering.getCourse().getId(),
                offering.getCourse().getCode(),
                offering.getCourse().getTitle(),
                offering.getAcademicTerm(),
                offering.getSection(),
                offering.getMaxSeats(),
                offering.getEnrolledCount(),
                offering.isEnrollmentOpen()
        );
    }
}

