package com.wipro.talentnext.student;

import com.wipro.talentnext.student.entity.Student;
import com.wipro.talentnext.student.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class StudentJpaApiApplicationTests {

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();
        studentRepository.save(new Student(null, "Aarav Sharma", "CSE", "aarav.sharma@example.com", 88.5));
        studentRepository.save(new Student(null, "Priya Nair", "ECE", "priya.nair@example.com", 91.0));
        studentRepository.save(new Student(null, "Rohan Verma", "CSE", "rohan.verma@example.com", 76.0));
    }

    @Test
    void testCrudOperations() {
        // findAll
        List<Student> all = studentRepository.findAll();
        assertThat(all).hasSize(3);

        // save & findById
        Student saved = studentRepository.save(new Student(null, "Sneha Iyer", "IT", "sneha.iyer@example.com", 95.0));
        Optional<Student> found = studentRepository.findById(saved.getStudentId());
        assertThat(found).isPresent();
        assertThat(found.get().getStudentName()).isEqualTo("Sneha Iyer");

        // deleteById
        studentRepository.deleteById(saved.getStudentId());
        assertThat(studentRepository.findById(saved.getStudentId())).isEmpty();
    }

    @Test
    void testCustomFinderMethods() {
        List<Student> cseStudents = studentRepository.findByDepartment("CSE");
        assertThat(cseStudents).hasSize(2);

        List<Student> byName = studentRepository.findByStudentName("Priya Nair");
        assertThat(byName).hasSize(1);
        assertThat(byName.get(0).getDepartment()).isEqualTo("ECE");

        List<Student> highScorers = studentRepository.findByMarksGreaterThan(85.0);
        assertThat(highScorers).hasSize(2);
    }
}
