package com.sms.faculty.repository;

import com.sms.faculty.entity.FacultyAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FacultyAssignmentRepository extends JpaRepository<FacultyAssignment, Long> {

    List<FacultyAssignment> findByFacultyId(Long facultyId);

    boolean existsByFacultyIdAndOfferingId(Long facultyId, Long offeringId);

    Optional<FacultyAssignment> findByFacultyIdAndOfferingId(Long facultyId, Long offeringId);

    boolean existsByOfferingIdAndFacultyAuthUserId(Long offeringId, Long authUserId);
}

