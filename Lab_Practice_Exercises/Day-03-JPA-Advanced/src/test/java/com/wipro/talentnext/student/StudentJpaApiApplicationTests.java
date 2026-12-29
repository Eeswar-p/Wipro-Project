package com.wipro.talentnext.student;

import com.wipro.talentnext.student.entity.Address;
import com.wipro.talentnext.student.entity.Course;
import com.wipro.talentnext.student.entity.Department;
import com.wipro.talentnext.student.entity.Student;
import com.wipro.talentnext.student.repository.CourseRepository;
import com.wipro.talentnext.student.repository.DepartmentRepository;
import com.wipro.talentnext.student.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class StudentJpaApiApplicationTests {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();
        departmentRepository.deleteAll();
        courseRepository.deleteAll();

        Department cse = departmentRepository.save(new Department("CSE"));
        Department ece = departmentRepository.save(new Department("ECE"));

        Course spring = courseRepository.save(new Course("Spring Boot", 4));
        Course react = courseRepository.save(new Course("React JS", 3));

        studentRepository.save(new Student(
                "Zara Khan", "zara.khan@example.com", 92.0,
                new Address("Bengaluru", "KA", "560001"), cse, List.of(spring, react)));

        studentRepository.save(new Student(
                "Aarav Sharma", "aarav.sharma@example.com", 88.5,
                new Address("Pune", "MH", "411001"), cse, List.of(spring)));

        studentRepository.save(new Student(
                "Priya Nair", "priya.nair@example.com", 95.5,
                new Address("Kochi", "KL", "682001"), ece, List.of(react)));
    }

    @Test
    void testPaginationAndSorting() {
        // Page by page (2 per page, sorted by studentName ascending)
        Page<Student> page0 = studentRepository.findAll(PageRequest.of(0, 2, Sort.by("studentName").ascending()));
        assertThat(page0.getContent()).hasSize(2);
        assertThat(page0.getTotalElements()).isEqualTo(3);
        assertThat(page0.getTotalPages()).isEqualTo(2);
        assertThat(page0.getContent().get(0).getStudentName()).isEqualTo("Aarav Sharma");

        // Sort by marks descending
        List<Student> byMarks = studentRepository.findAll(Sort.by("marks").descending());
        assertThat(byMarks.get(0).getStudentName()).isEqualTo("Priya Nair");
        assertThat(byMarks.get(0).getMarks()).isEqualTo(95.5);

        // Filter by department
        Page<Student> csePage = studentRepository.findByDepartmentDepartmentName("CSE", PageRequest.of(0, 5));
        assertThat(csePage.getContent()).hasSize(2);
    }

    @Test
    void testEntityRelationshipsAndJpqlQueries() {
        // One-to-One, Many-to-One, Many-to-Many
        List<Student> cseStudents = studentRepository.findStudentsByDepartmentJpql("CSE");
        assertThat(cseStudents).hasSize(2);
        assertThat(cseStudents.get(0).getAddress()).isNotNull();

        // Top students JPQL
        List<Student> topStudents = studentRepository.findTopStudentsJpql(90.0);
        assertThat(topStudents).hasSize(2);
        assertThat(topStudents.get(0).getStudentName()).isEqualTo("Priya Nair");

        // Course Many-to-Many JPQL
        List<Student> springStudents = studentRepository.findStudentsByCourseJpql("Spring Boot");
        assertThat(springStudents).hasSize(2);
    }
}
