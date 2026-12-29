package com.wipro.talentnext.student.dto;

public class MarksDetailResponse {
    private Long marksId;
    private double score;
    private StudentDTO student;
    private CourseDTO course;

    public MarksDetailResponse() {}

    public MarksDetailResponse(Long marksId, double score, StudentDTO student, CourseDTO course) {
        this.marksId = marksId;
        this.score = score;
        this.student = student;
        this.course = course;
    }

    public Long getMarksId() { return marksId; }
    public void setMarksId(Long marksId) { this.marksId = marksId; }
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
    public StudentDTO getStudent() { return student; }
    public void setStudent(StudentDTO student) { this.student = student; }
    public CourseDTO getCourse() { return course; }
    public void setCourse(CourseDTO course) { this.course = course; }
}
