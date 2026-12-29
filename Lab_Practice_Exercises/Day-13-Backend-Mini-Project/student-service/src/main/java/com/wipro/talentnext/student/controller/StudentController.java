package com.wipro.talentnext.student.controller;

import com.wipro.talentnext.student.dto.StudentCourseResponse;
import com.wipro.talentnext.student.entity.Student;
import com.wipro.talentnext.student.service.StudentService;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;
    private final CircuitBreakerRegistry circuitBreakerRegistry;

    public StudentController(StudentService studentService, CircuitBreakerRegistry circuitBreakerRegistry) {
        this.studentService = studentService;
        this.circuitBreakerRegistry = circuitBreakerRegistry;
    }

    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        return studentService.getStudentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.createStudent(student));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/course/{courseId}")
    public ResponseEntity<StudentCourseResponse> getStudentWithCourse(@PathVariable Long id, @PathVariable Long courseId) {
        return ResponseEntity.ok(studentService.getStudentWithCourse(id, courseId));
    }

    @GetMapping("/circuit-breaker/state")
    public ResponseEntity<Map<String, Object>> getCircuitBreakerState() {
        CircuitBreaker cb = circuitBreakerRegistry.circuitBreaker("courseService");
        return ResponseEntity.ok(Map.of(
                "name", cb.getName(),
                "state", cb.getState().name(),
                "failureRate", cb.getMetrics().getFailureRate(),
                "numberOfFailedCalls", cb.getMetrics().getNumberOfFailedCalls(),
                "numberOfSuccessfulCalls", cb.getMetrics().getNumberOfSuccessfulCalls()
        ));
    }
}
