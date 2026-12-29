package com.sms.result.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "semester_summaries", uniqueConstraints = {
        @UniqueConstraint(name = "uk_summary_student_sem_term", columnNames = {"student_id", "semester", "academic_term"})
})
public class SemesterSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "auth_user_id", nullable = false)
    private Long authUserId;

    @Column(nullable = false)
    private int semester;

    @Column(name = "academic_term", nullable = false, length = 50)
    private String academicTerm;

    @Column(name = "total_credits", nullable = false)
    private int totalCredits;

    @Column(name = "earned_credits", nullable = false)
    private int earnedCredits;

    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal sgpa;

    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal cgpa;

    @Enumerated(EnumType.STRING)
    @Column(name = "result_status", nullable = false, length = 10)
    private ResultOutcome resultStatus;

    @Column(name = "published_at", nullable = false)
    private Instant publishedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getAuthUserId() { return authUserId; }
    public void setAuthUserId(Long authUserId) { this.authUserId = authUserId; }
    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }
    public String getAcademicTerm() { return academicTerm; }
    public void setAcademicTerm(String academicTerm) { this.academicTerm = academicTerm; }
    public int getTotalCredits() { return totalCredits; }
    public void setTotalCredits(int totalCredits) { this.totalCredits = totalCredits; }
    public int getEarnedCredits() { return earnedCredits; }
    public void setEarnedCredits(int earnedCredits) { this.earnedCredits = earnedCredits; }
    public BigDecimal getSgpa() { return sgpa; }
    public void setSgpa(BigDecimal sgpa) { this.sgpa = sgpa; }
    public BigDecimal getCgpa() { return cgpa; }
    public void setCgpa(BigDecimal cgpa) { this.cgpa = cgpa; }
    public ResultOutcome getResultStatus() { return resultStatus; }
    public void setResultStatus(ResultOutcome resultStatus) { this.resultStatus = resultStatus; }
    public Instant getPublishedAt() { return publishedAt; }
    public void setPublishedAt(Instant publishedAt) { this.publishedAt = publishedAt; }
}

