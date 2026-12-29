package com.sms.student.dto;

import com.sms.student.entity.AcademicStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record AdminUpdateStudentRequest(
        Long departmentId,
        Integer batchYear,
        @Min(1) @Max(10) Integer currentSemester,
        Long advisorFacultyId,
        AcademicStatus academicStatus,
        @Size(max = 150) String guardianName,
        @Size(max = 30) String guardianPhone
) {
}

