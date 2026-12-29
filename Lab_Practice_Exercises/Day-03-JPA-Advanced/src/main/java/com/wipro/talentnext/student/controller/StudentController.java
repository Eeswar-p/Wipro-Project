package com.wipro.talentnext.student.controller;

import com.wipro.talentnext.student.entity.Student;
import com.wipro.talentnext.student.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentRepository studentRepository;

    public StudentController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(studentRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        return studentRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        student.setStudentId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(studentRepository.save(student));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        if (!studentRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        studentRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Exercise 1: Pagination & Sorting
    @GetMapping("/page")
    public ResponseEntity<Page<Student>> getStudentsPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "studentName") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(studentRepository.findAll(pageable));
    }

    @GetMapping("/sorted/name")
    public ResponseEntity<List<Student>> getStudentsSortedByName() {
        return ResponseEntity.ok(studentRepository.findAll(Sort.by("studentName").ascending()));
    }

    @GetMapping("/sorted/marks")
    public ResponseEntity<List<Student>> getStudentsSortedByMarks() {
        return ResponseEntity.ok(studentRepository.findAll(Sort.by("marks").descending()));
    }

    @GetMapping("/department/{departmentName}")
    public ResponseEntity<Page<Student>> getStudentsByDepartment(
            @PathVariable String departmentName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(studentRepository.findByDepartmentDepartmentName(
                departmentName, PageRequest.of(page, size, Sort.by("studentName").ascending())));
    }

    // Exercise 3: Custom JPQL Endpoints
    @GetMapping("/jpql/department/{departmentName}")
    public ResponseEntity<List<Student>> getStudentsByDepartmentJpql(@PathVariable String departmentName) {
        return ResponseEntity.ok(studentRepository.findStudentsByDepartmentJpql(departmentName));
    }

    @GetMapping("/jpql/top/{minMarks}")
    public ResponseEntity<List<Student>> getTopStudentsJpql(@PathVariable double minMarks) {
        return ResponseEntity.ok(studentRepository.findTopStudentsJpql(minMarks));
    }

    @GetMapping("/jpql/course/{courseName}")
    public ResponseEntity<List<Student>> getStudentsByCourseJpql(@PathVariable String courseName) {
        return ResponseEntity.ok(studentRepository.findStudentsByCourseJpql(courseName));
    }
}
