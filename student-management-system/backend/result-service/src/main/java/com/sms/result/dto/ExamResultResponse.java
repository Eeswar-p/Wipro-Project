package com.sms.result.dto;

import com.sms.result.entity.ExamResult;
import com.sms.result.entity.ResultStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record ExamResultResponse(
        Long id,
        Long studentId,
        Long authUserId,
        Long offeringId,
        String academicTerm,
        int semester,
        int credits,
        String courseCode,
        String courseTitle,
        BigDecimal internalMarks,
        BigDecimal externalMarks,
        BigDecimal totalMarks,
        String grade,
        Integer gradePoint,
        ResultStatus status,
        Instant publishedAt
) {
    public static ExamResultResponse from(ExamResult r) {
        return new ExamResultResponse(
                r.getId(),
                r.getStudentId(),
                r.getAuthUserId(),
                r.getOfferingId(),
                r.getAcademicTerm(),
                r.getSemester(),
                r.getCredits(),
                r.getCourseCode(),
                r.getCourseTitle(),
                r.getInternalMarks(),
                r.getExternalMarks(),
                r.getTotalMarks(),
                r.getGrade(),
                r.getGradePoint(),
                r.getStatus(),
                r.getPublishedAt()
        );
    }
}

