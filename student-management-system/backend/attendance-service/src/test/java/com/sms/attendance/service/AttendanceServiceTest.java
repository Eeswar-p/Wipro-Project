package com.sms.attendance.service;

import com.sms.attendance.client.CourseClient;
import com.sms.attendance.client.FacultyClient;
import com.sms.attendance.client.StudentClient;
import com.sms.attendance.dto.*;
import com.sms.attendance.entity.AttendanceRecord;
import com.sms.attendance.entity.AttendanceSession;
import com.sms.attendance.entity.AttendanceStatus;
import com.sms.attendance.kafka.AttendanceEventProducer;
import com.sms.attendance.repository.AttendanceAlertLogRepository;
import com.sms.attendance.repository.AttendanceRecordRepository;
import com.sms.attendance.repository.AttendanceSessionRepository;
import com.sms.common.event.AttendanceLowEvent;
import com.sms.common.exception.BusinessRuleException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {

    @Mock
    private AttendanceSessionRepository sessionRepository;

    @Mock
    private AttendanceRecordRepository recordRepository;

    @Mock
    private AttendanceAlertLogRepository alertLogRepository;

    @Mock
    private FacultyClient facultyClient;

    @Mock
    private CourseClient courseClient;

    @Mock
    private StudentClient studentClient;

    private List<AttendanceLowEvent> publishedEvents;
    private AttendanceService attendanceService;

    private OfferingDto sampleOffering;

    @BeforeEach
    void setUp() {
        publishedEvents = new ArrayList<>();
        AttendanceEventProducer stubProducer = new AttendanceEventProducer(null) {
            @Override
            public void publishAttendanceLow(AttendanceLowEvent payload) {
                publishedEvents.add(payload);
            }
        };
        attendanceService = new AttendanceService(
                sessionRepository,
                recordRepository,
                alertLogRepository,
                facultyClient,
                courseClient,
                studentClient,
                stubProducer
        );
        sampleOffering = new OfferingDto(100L, 10L, "CS101", "Intro to CS", "2026-FALL", "A");
    }

    @Test
    void getMySummary_zeroSessions_returnsZeroPercentAndNoEvents() {
        when(studentClient.getMyProfile()).thenReturn(new StudentDto(5L, 50L, "R1", "Alice", "a@sms.local"));
        when(recordRepository.findByStudentId(5L)).thenReturn(List.of());

        StudentAttendanceSummaryResponse res = attendanceService.getMySummary();
        assertThat(res.overallPercentage()).isEqualTo(0.0);
        assertThat(res.totalSessions()).isEqualTo(0L);
        assertThat(publishedEvents).isEmpty();
    }

    @Test
    void getMySummary_excusedCountsAsAttended() {
        AttendanceSession s1 = session(1L, 100L);
        AttendanceSession s2 = session(2L, 100L);
        AttendanceRecord r1 = record(1L, s1, 5L, 50L, AttendanceStatus.PRESENT);
        AttendanceRecord r2 = record(2L, s2, 5L, 50L, AttendanceStatus.EXCUSED);

        when(studentClient.getMyProfile()).thenReturn(new StudentDto(5L, 50L, "R1", "Alice", "a@sms.local"));
        when(recordRepository.findByStudentId(5L)).thenReturn(List.of(r1, r2));
        when(courseClient.getOfferingsByIds("100")).thenReturn(List.of(sampleOffering));

        StudentAttendanceSummaryResponse res = attendanceService.getMySummary();
        assertThat(res.overallPercentage()).isEqualTo(100.0);
        assertThat(res.totalAttended()).isEqualTo(2L);
    }

    @Test
    void createSession_belowThreshold_emitsAttendanceLowEventAfterCommit() {
        when(facultyClient.checkAssignment(100L, 30L)).thenReturn(new AssignmentCheckDto(true, 3L));
        when(sessionRepository.existsByOfferingIdAndSessionDateAndSlot(100L, LocalDate.of(2026, 9, 1), "GENERAL")).thenReturn(false);
        when(courseClient.getOfferingEnrollments(100L)).thenReturn(List.of(new EnrollmentDto(1L, 5L, 50L, 100L, "ENROLLED")));
        when(sessionRepository.save(any(AttendanceSession.class))).thenAnswer(inv -> {
            AttendanceSession s = inv.getArgument(0);
            s.setId(10L);
            return s;
        });
        when(recordRepository.save(any(AttendanceRecord.class))).thenAnswer(inv -> inv.getArgument(0));
        when(courseClient.getOfferingById(100L)).thenReturn(sampleOffering);

        AttendanceSession s10 = session(10L, 100L);
        when(recordRepository.findByStudentIdAndSessionOfferingIdOrderBySessionSessionDateDesc(5L, 100L))
                .thenReturn(List.of(record(1L, s10, 5L, 50L, AttendanceStatus.ABSENT)));
        when(alertLogRepository.findByStudentIdAndOfferingId(5L, 100L)).thenReturn(Optional.empty());

        CreateSessionRequest req = new CreateSessionRequest(
                100L, null, LocalDate.of(2026, 9, 1), "GENERAL", "Intro",
                List.of(new CreateSessionRequest.RecordEntry(5L, AttendanceStatus.ABSENT, "Sick"))
        );

        TransactionSynchronizationManager.initSynchronization();
        try {
            attendanceService.createSession(req, 30L, false);
            assertThat(publishedEvents).isEmpty();
            for (TransactionSynchronization sync : TransactionSynchronizationManager.getSynchronizations()) {
                sync.afterCommit();
            }
            assertThat(publishedEvents).hasSize(1);
            assertThat(publishedEvents.get(0).percentage()).isEqualTo(0.0);
            assertThat(publishedEvents.get(0).courseCode()).isEqualTo("CS101");
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void createSession_aboveThreshold_emitsNoEvent() {
        when(facultyClient.checkAssignment(100L, 30L)).thenReturn(new AssignmentCheckDto(true, 3L));
        when(courseClient.getOfferingEnrollments(100L)).thenReturn(List.of(new EnrollmentDto(1L, 5L, 50L, 100L, "ENROLLED")));
        when(sessionRepository.save(any(AttendanceSession.class))).thenAnswer(inv -> inv.getArgument(0));
        when(recordRepository.save(any(AttendanceRecord.class))).thenAnswer(inv -> inv.getArgument(0));

        CreateSessionRequest req = new CreateSessionRequest(
                100L, null, LocalDate.of(2026, 9, 1), "GENERAL", "Intro",
                List.of(new CreateSessionRequest.RecordEntry(5L, AttendanceStatus.PRESENT, null))
        );
        attendanceService.createSession(req, 30L, false);
        assertThat(publishedEvents).isEmpty();
    }

    @Test
    void createSession_unassignedFaculty_throwsAccessDenied() {
        when(facultyClient.checkAssignment(100L, 99L)).thenReturn(new AssignmentCheckDto(false, null));

        CreateSessionRequest req = new CreateSessionRequest(
                100L, null, LocalDate.of(2026, 9, 1), "GENERAL", "Intro",
                List.of(new CreateSessionRequest.RecordEntry(5L, AttendanceStatus.PRESENT, null))
        );

        assertThatThrownBy(() -> attendanceService.createSession(req, 99L, false))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void createSession_nonEnrolledStudent_throwsBadRequest() {
        when(facultyClient.checkAssignment(100L, 30L)).thenReturn(new AssignmentCheckDto(true, 3L));
        when(courseClient.getOfferingEnrollments(100L)).thenReturn(List.of());

        CreateSessionRequest req = new CreateSessionRequest(
                100L, null, LocalDate.of(2026, 9, 1), "GENERAL", "Intro",
                List.of(new CreateSessionRequest.RecordEntry(999L, AttendanceStatus.PRESENT, null))
        );

        assertThatThrownBy(() -> attendanceService.createSession(req, 30L, false))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void createSession_duplicateStudentInPayload_throwsBadRequest() {
        when(facultyClient.checkAssignment(100L, 30L)).thenReturn(new AssignmentCheckDto(true, 3L));

        CreateSessionRequest req = new CreateSessionRequest(
                100L, null, LocalDate.of(2026, 9, 1), "GENERAL", "Intro",
                List.of(
                        new CreateSessionRequest.RecordEntry(5L, AttendanceStatus.PRESENT, null),
                        new CreateSessionRequest.RecordEntry(5L, AttendanceStatus.ABSENT, null)
                )
        );

        assertThatThrownBy(() -> attendanceService.createSession(req, 30L, false))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void getStudentSummary_nonOwnerStudent_throwsAccessDenied() {
        when(studentClient.getMyProfile()).thenReturn(new StudentDto(5L, 50L, "R1", "Alice", "a@sms.local"));

        assertThatThrownBy(() -> attendanceService.getStudentSummary(999L, 50L, false))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void updateRecord_toAbsentBelowThreshold_emitsAlert() {
        AttendanceSession s1 = session(1L, 100L);
        AttendanceRecord existing = record(11L, s1, 5L, 50L, AttendanceStatus.PRESENT);

        when(recordRepository.findById(11L)).thenReturn(Optional.of(existing));
        when(facultyClient.checkAssignment(100L, 30L)).thenReturn(new AssignmentCheckDto(true, 3L));
        when(recordRepository.save(any(AttendanceRecord.class))).thenAnswer(inv -> inv.getArgument(0));
        when(courseClient.getOfferingById(100L)).thenReturn(sampleOffering);
        when(recordRepository.findByStudentIdAndSessionOfferingIdOrderBySessionSessionDateDesc(5L, 100L))
                .thenReturn(List.of(existing));
        when(alertLogRepository.findByStudentIdAndOfferingId(5L, 100L)).thenReturn(Optional.empty());

        attendanceService.updateRecord(11L, new UpdateRecordRequest(AttendanceStatus.ABSENT, "Corrected"), 30L, false);
        assertThat(publishedEvents).hasSize(1);
    }

    private AttendanceSession session(Long id, Long offeringId) {
        AttendanceSession s = new AttendanceSession();
        s.setId(id);
        s.setOfferingId(offeringId);
        s.setSessionDate(LocalDate.of(2026, 9, 1));
        s.setSlot("GENERAL");
        return s;
    }

    private AttendanceRecord record(Long id, AttendanceSession s, Long studentId, Long authUserId, AttendanceStatus status) {
        AttendanceRecord r = new AttendanceRecord();
        r.setId(id);
        r.setSession(s);
        r.setStudentId(studentId);
        r.setAuthUserId(authUserId);
        r.setStatus(status);
        return r;
    }
}

