package com.wipro.talentnext.student.dto;

import com.wipro.talentnext.student.entity.Student;

public class StudentCourseResponse {
    private Student student;
    private CourseDTO course;
    private boolean fallback;
    private String message;

    public StudentCourseResponse() {}

    public StudentCourseResponse(Student student, CourseDTO course, boolean fallback, String message) {
        this.student = student;
        this.course = course;
        this.fallback = fallback;
        this.message = message;
    }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public CourseDTO getCourse() { return course; }
    public void setCourse(CourseDTO course) { this.course = course; }
    public boolean isFallback() { return fallback; }
    public void setFallback(boolean fallback) { this.fallback = fallback; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
