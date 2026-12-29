package com.wipro.talentnext.student.marks;

import com.wipro.talentnext.student.course.CourseService;
import com.wipro.talentnext.student.studentmodule.StudentService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class MarksService {
    private final Map<Long, Marks> store = new ConcurrentHashMap<>();
    private final AtomicLong idGen = new AtomicLong(1);
    private final StudentService studentService;
    private final CourseService courseService;

    public MarksService(StudentService studentService, CourseService courseService) {
        this.studentService = studentService;
        this.courseService = courseService;
        save(new Marks(null, 1L, 1L, 92.0));
    }

    public List<Marks> findAll() {
        return new ArrayList<>(store.values());
    }

    public Marks save(Marks marks) {
        if (studentService.findById(marks.getStudentId()) == null) {
            throw new IllegalArgumentException("Invalid studentId: " + marks.getStudentId());
        }
        if (courseService.findById(marks.getCourseId()) == null) {
            throw new IllegalArgumentException("Invalid courseId: " + marks.getCourseId());
        }
        Long id = marks.getMarksId() != null ? marks.getMarksId() : idGen.getAndIncrement();
        marks.setMarksId(id);
        store.put(id, marks);
        return marks;
    }
}
