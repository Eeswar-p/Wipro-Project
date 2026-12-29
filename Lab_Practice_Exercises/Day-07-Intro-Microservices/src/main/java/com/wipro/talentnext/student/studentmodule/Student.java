package com.wipro.talentnext.student.studentmodule;

public class Student {
    private Long studentId;
    private String studentName;
    private String email;
    private Long departmentId;

    public Student() {}

    public Student(Long studentId, String studentName, String email, Long departmentId) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.email = email;
        this.departmentId = departmentId;
    }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
}
