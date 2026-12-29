package com.wipro.talentnext.student.service;

import com.wipro.talentnext.student.client.CourseClient;
import com.wipro.talentnext.student.dto.CourseDTO;
import com.wipro.talentnext.student.dto.StudentCourseResponse;
import com.wipro.talentnext.student.entity.Student;
import com.wipro.talentnext.student.repository.StudentRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final CourseClient courseClient;

    public StudentService(StudentRepository studentRepository, CourseClient courseClient) {
        this.studentRepository = studentRepository;
        this.courseClient = courseClient;
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }

    public Student createStudent(Student student) {
        student.setStudentId(null);
        return studentRepository.save(student);
    }

    public void deleteStudent(Long id) {
        studentRepository.deleteById(id);
    }

    @CircuitBreaker(name = "courseService", fallbackMethod = "courseServiceFallback")
    public StudentCourseResponse getStudentWithCourse(Long studentId, Long courseId) {
        Student student = studentRepository.findById(studentId).orElse(null);
        CourseDTO course = courseClient.getCourseById(courseId);
        return new StudentCourseResponse(student, course, false, "Fetched from course-service");
    }

    public StudentCourseResponse courseServiceFallback(Long studentId, Long courseId, Throwable ex) {
        Student student = studentRepository.findById(studentId).orElse(null);
        CourseDTO fallbackCourse = new CourseDTO(courseId, "Course Service Temporarily Unavailable", 0);
        return new StudentCourseResponse(
                student,
                fallbackCourse,
                true,
                "Fallback triggered: " + ex.getClass().getSimpleName() + " - " + ex.getMessage());
    }
}
