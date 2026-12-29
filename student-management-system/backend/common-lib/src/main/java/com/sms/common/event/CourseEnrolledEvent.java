package com.sms.common.event;

public record CourseEnrolledEvent(
        Long enrollmentId,
        Long studentId,
        Long authUserId,
        Long offeringId,
        String courseCode,
        String courseTitle,
        String academicTerm
) {
}
