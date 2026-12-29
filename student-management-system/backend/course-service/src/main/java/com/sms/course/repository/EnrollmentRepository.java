package com.sms.course.repository;

import com.sms.course.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    Optional<Enrollment> findByStudentIdAndOfferingId(Long studentId, Long offeringId);

    List<Enrollment> findByStudentId(Long studentId);

    List<Enrollment> findByOfferingId(Long offeringId);
}

