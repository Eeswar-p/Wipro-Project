package com.wipro.talentnext.student.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "students")
@Schema(description = "Student entity representing a registered student")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Unique auto-generated student ID", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long studentId;

    @NotBlank(message = "Student name cannot be empty")
    @Column(nullable = false)
    @Schema(description = "Full name of the student", example = "Aarav Sharma")
    private String studentName;

    @NotBlank(message = "Department cannot be empty")
    @Column(nullable = false)
    @Schema(description = "Academic department", example = "CSE")
    private String department;

    @NotBlank(message = "Email cannot be empty")
    @Email(message = "Email must be valid")
    @Column(nullable = false, unique = true)
    @Schema(description = "Unique student email address", example = "aarav.sharma@example.com")
    private String email;

    @Min(value = 0, message = "Marks must be between 0 and 100")
    @Max(value = 100, message = "Marks must be between 0 and 100")
    @Schema(description = "Student marks between 0 and 100", example = "88.5")
    private double marks;

    public Student() {
    }

    public Student(Long studentId, String studentName, String department, String email, double marks) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.department = department;
        this.email = email;
        this.marks = marks;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public double getMarks() {
        return marks;
    }

    public void setMarks(double marks) {
        this.marks = marks;
    }
}
