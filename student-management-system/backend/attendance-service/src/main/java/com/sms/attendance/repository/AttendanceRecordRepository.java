package com.sms.attendance.repository;

import com.sms.attendance.entity.AttendanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {

    List<AttendanceRecord> findBySessionId(Long sessionId);

    List<AttendanceRecord> findByStudentId(Long studentId);

    List<AttendanceRecord> findByStudentIdAndSessionOfferingIdOrderBySessionSessionDateDesc(Long studentId, Long offeringId);

    List<AttendanceRecord> findBySessionOfferingId(Long offeringId);
}

