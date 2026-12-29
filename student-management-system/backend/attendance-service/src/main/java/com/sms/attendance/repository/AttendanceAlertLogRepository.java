package com.sms.attendance.repository;

import com.sms.attendance.entity.AttendanceAlertLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AttendanceAlertLogRepository extends JpaRepository<AttendanceAlertLog, Long> {

    Optional<AttendanceAlertLog> findByStudentIdAndOfferingId(Long studentId, Long offeringId);
}

