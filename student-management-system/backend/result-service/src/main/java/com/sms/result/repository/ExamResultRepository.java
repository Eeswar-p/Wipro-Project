package com.sms.result.repository;

import com.sms.result.entity.ExamResult;
import com.sms.result.entity.ResultStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExamResultRepository extends JpaRepository<ExamResult, Long> {

    Optional<ExamResult> findByStudentIdAndOfferingIdAndAcademicTerm(Long studentId, Long offeringId, String academicTerm);

    List<ExamResult> findByAcademicTermAndSemester(String academicTerm, int semester);

    List<ExamResult> findByAcademicTermAndSemesterAndOfferingId(String academicTerm, int semester, Long offeringId);

    List<ExamResult> findByStudentIdAndSemesterAndStatus(Long studentId, int semester, ResultStatus status);

    List<ExamResult> findByStudentIdAndSemester(Long studentId, int semester);

    List<ExamResult> findByStudentIdAndStatusOrderBySemesterAsc(Long studentId, ResultStatus status);

    List<ExamResult> findByStudentIdOrderBySemesterAsc(Long studentId);

    List<ExamResult> findByOfferingId(Long offeringId);

    List<ExamResult> findByOfferingIdInAndStatus(List<Long> offeringIds, ResultStatus status);
}

