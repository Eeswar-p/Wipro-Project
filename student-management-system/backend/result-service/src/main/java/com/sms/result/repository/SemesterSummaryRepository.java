package com.sms.result.repository;

import com.sms.result.entity.SemesterSummary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SemesterSummaryRepository extends JpaRepository<SemesterSummary, Long> {

    Optional<SemesterSummary> findByStudentIdAndSemesterAndAcademicTerm(Long studentId, int semester, String academicTerm);

    List<SemesterSummary> findByStudentIdOrderBySemesterAsc(Long studentId);

    List<SemesterSummary> findByStudentIdInAndAcademicTermAndSemester(List<Long> studentIds, String academicTerm, int semester);
}

