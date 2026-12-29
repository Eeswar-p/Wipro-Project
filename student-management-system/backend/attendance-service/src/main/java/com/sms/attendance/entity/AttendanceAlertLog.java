package com.sms.attendance.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "attendance_alert_logs", uniqueConstraints = {
        @UniqueConstraint(name = "uk_att_alert_student_offering", columnNames = {"student_id", "offering_id"})
})
public class AttendanceAlertLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "offering_id", nullable = false)
    private Long offeringId;

    @Column(name = "last_alert_date", nullable = false)
    private LocalDate lastAlertDate;

    @Column(name = "last_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal lastPercentage;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getOfferingId() { return offeringId; }
    public void setOfferingId(Long offeringId) { this.offeringId = offeringId; }
    public LocalDate getLastAlertDate() { return lastAlertDate; }
    public void setLastAlertDate(LocalDate lastAlertDate) { this.lastAlertDate = lastAlertDate; }
    public BigDecimal getLastPercentage() { return lastPercentage; }
    public void setLastPercentage(BigDecimal lastPercentage) { this.lastPercentage = lastPercentage; }
}

