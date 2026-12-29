package com.wipro.talentnext.student.course;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class CourseService {
    private final Map<Long, Course> store = new ConcurrentHashMap<>();
    private final AtomicLong idGen = new AtomicLong(1);

    public CourseService() {
        save(new Course(null, "Spring Boot", 4));
        save(new Course(null, "Microservices", 4));
    }

    public List<Course> findAll() {
        return new ArrayList<>(store.values());
    }

    public Course findById(Long id) {
        return store.get(id);
    }

    public Course save(Course course) {
        Long id = course.getCourseId() != null ? course.getCourseId() : idGen.getAndIncrement();
        course.setCourseId(id);
        store.put(id, course);
        return course;
    }
}
