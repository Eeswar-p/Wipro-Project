package com.sms.attendance.repository;

import com.sms.attendance.entity.AttendanceSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, Long> {

    boolean existsByOfferingIdAndSessionDateAndSlot(Long offeringId, LocalDate sessionDate, String slot);

    List<AttendanceSession> findByOfferingIdOrderBySessionDateDesc(Long offeringId);
}

