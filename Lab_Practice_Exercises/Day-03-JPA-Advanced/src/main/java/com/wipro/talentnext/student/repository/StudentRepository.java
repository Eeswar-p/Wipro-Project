package com.wipro.talentnext.student.repository;

import com.wipro.talentnext.student.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // Exercise 1: Retrieve students belonging to a particular department with pagination
    Page<Student> findByDepartmentDepartmentName(String departmentName, Pageable pageable);

    // Exercise 3: Custom JPQL queries
    @Query("SELECT s FROM Student s WHERE s.department.departmentName = :deptName")
    List<Student> findStudentsByDepartmentJpql(@Param("deptName") String departmentName);

    @Query("SELECT s FROM Student s WHERE s.marks >= :minMarks ORDER BY s.marks DESC")
    List<Student> findTopStudentsJpql(@Param("minMarks") double minMarks);

    @Query("SELECT s FROM Student s JOIN s.courses c WHERE c.courseName = :courseName")
    List<Student> findStudentsByCourseJpql(@Param("courseName") String courseName);
}
