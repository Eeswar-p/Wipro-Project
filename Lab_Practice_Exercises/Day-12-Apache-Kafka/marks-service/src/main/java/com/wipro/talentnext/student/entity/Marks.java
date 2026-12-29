package com.wipro.talentnext.student.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "marks")
public class Marks {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long marksId;

    private Long studentId;
    private Long courseId;
    private double score;

    public Marks() {}

    public Marks(Long marksId, Long studentId, Long courseId, double score) {
        this.marksId = marksId;
        this.studentId = studentId;
        this.courseId = courseId;
        this.score = score;
    }

    public Long getMarksId() { return marksId; }
    public void setMarksId(Long marksId) { this.marksId = marksId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
}
