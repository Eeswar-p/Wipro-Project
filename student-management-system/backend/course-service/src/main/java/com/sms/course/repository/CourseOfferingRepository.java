package com.sms.course.repository;

import com.sms.course.entity.CourseOffering;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface CourseOfferingRepository extends JpaRepository<CourseOffering, Long>, JpaSpecificationExecutor<CourseOffering> {

    boolean existsByCourseIdAndAcademicTermAndSection(Long courseId, String academicTerm, String section);

    List<CourseOffering> findByIdIn(List<Long> ids);
}

