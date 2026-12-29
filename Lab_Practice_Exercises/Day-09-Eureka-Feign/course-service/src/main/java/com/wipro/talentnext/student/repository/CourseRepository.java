package com.wipro.talentnext.student.repository;

import com.wipro.talentnext.student.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
}
