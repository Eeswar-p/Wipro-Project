package com.wipro.talentnext.student.service;

import com.wipro.talentnext.student.entity.Course;
import com.wipro.talentnext.student.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CourseService {
    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public List<Course> getAllCourses() { return courseRepository.findAll(); }
    public Optional<Course> getCourseById(Long id) { return courseRepository.findById(id); }

    public Course createCourse(Course course) {
        course.setCourseId(null);
        return courseRepository.save(course);
    }

    public void deleteCourse(Long id) { courseRepository.deleteById(id); }
}
