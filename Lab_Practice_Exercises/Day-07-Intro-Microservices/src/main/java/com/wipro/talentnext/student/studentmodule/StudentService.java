package com.wipro.talentnext.student.studentmodule;

import com.wipro.talentnext.student.department.DepartmentService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class StudentService {
    private final Map<Long, Student> store = new ConcurrentHashMap<>();
    private final AtomicLong idGen = new AtomicLong(1);
    private final DepartmentService departmentService;

    public StudentService(DepartmentService departmentService) {
        this.departmentService = departmentService;
        save(new Student(null, "Aarav Sharma", "aarav.sharma@example.com", 1L));
    }

    public List<Student> findAll() {
        return new ArrayList<>(store.values());
    }

    public Student findById(Long id) {
        return store.get(id);
    }

    public Student save(Student student) {
        if (student.getDepartmentId() != null && departmentService.findById(student.getDepartmentId()) == null) {
            throw new IllegalArgumentException("Invalid departmentId: " + student.getDepartmentId());
        }
        Long id = student.getStudentId() != null ? student.getStudentId() : idGen.getAndIncrement();
        student.setStudentId(id);
        store.put(id, student);
        return student;
    }
}
