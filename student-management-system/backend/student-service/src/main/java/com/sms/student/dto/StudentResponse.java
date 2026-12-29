package com.sms.student.dto;

import com.sms.student.entity.AcademicStatus;
import com.sms.student.entity.Student;
import java.time.Instant;

public record StudentResponse(
        Long id,
        Long authUserId,
        String rollNumber,
        String fullName,
        String email,
        Long departmentId,
        Integer batchYear,
        int currentSemester,
        Long advisorFacultyId,
        String guardianName,
        String guardianPhone,
        AcademicStatus academicStatus,
        Instant createdAt,
        Instant updatedAt
) {
    public static StudentResponse from(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getAuthUserId(),
                student.getRollNumber(),
                student.getFullName(),
                student.getEmail(),
                student.getDepartmentId(),
                student.getBatchYear(),
                student.getCurrentSemester(),
                student.getAdvisorFacultyId(),
                student.getGuardianName(),
                student.getGuardianPhone(),
                student.getAcademicStatus(),
                student.getCreatedAt(),
                student.getUpdatedAt()
        );
    }
}

