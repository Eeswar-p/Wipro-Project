package com.sms.attendance.service;

import com.sms.attendance.client.CourseClient;
import com.sms.attendance.client.FacultyClient;
import com.sms.attendance.client.StudentClient;
import com.sms.attendance.dto.*;
import com.sms.attendance.entity.AttendanceAlertLog;
import com.sms.attendance.entity.AttendanceRecord;
import com.sms.attendance.entity.AttendanceSession;
import com.sms.attendance.entity.AttendanceStatus;
import com.sms.attendance.kafka.AttendanceEventProducer;
import com.sms.attendance.repository.AttendanceAlertLogRepository;
import com.sms.attendance.repository.AttendanceRecordRepository;
import com.sms.attendance.repository.AttendanceSessionRepository;
import com.sms.common.constant.RoleConstants;
import com.sms.common.event.AttendanceLowEvent;
import com.sms.common.exception.BusinessRuleException;
import com.sms.common.exception.ConflictException;
import com.sms.common.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AttendanceService {

    private final AttendanceSessionRepository sessionRepository;
    private final AttendanceRecordRepository recordRepository;
    private final AttendanceAlertLogRepository alertLogRepository;
    private final FacultyClient facultyClient;
    private final CourseClient courseClient;
    private final StudentClient studentClient;
    private final AttendanceEventProducer eventProducer;

    @Value("${sms.attendance.low-threshold:75.0}")
    private double lowThreshold = 75.0;

    public AttendanceService(
            AttendanceSessionRepository sessionRepository,
            AttendanceRecordRepository recordRepository,
            AttendanceAlertLogRepository alertLogRepository,
            FacultyClient facultyClient,
            CourseClient courseClient,
            StudentClient studentClient,
            AttendanceEventProducer eventProducer
    ) {
        this.sessionRepository = sessionRepository;
        this.recordRepository = recordRepository;
        this.alertLogRepository = alertLogRepository;
        this.facultyClient = facultyClient;
        this.courseClient = courseClient;
        this.studentClient = studentClient;
        this.eventProducer = eventProducer;
    }

    @Transactional
    public SessionResponse createSession(CreateSessionRequest request, Long callerAuthUserId, boolean isAdmin) {
        Long resolvedFacultyId = verifyFacultyOrAdmin(request.offeringId(), callerAuthUserId, isAdmin, request.facultyId());

        String slot = (request.slot() != null && !request.slot().isBlank())
                ? request.slot().trim().toUpperCase(Locale.ROOT)
                : "GENERAL";
        if (sessionRepository.existsByOfferingIdAndSessionDateAndSlot(request.offeringId(), request.sessionDate(), slot)) {
            throw new ConflictException("Attendance session already exists for offering, date, and slot");
        }

        // Validate no duplicate studentIds in payload
        Set<Long> seenStudents = new HashSet<>();
        for (CreateSessionRequest.RecordEntry entry : request.records()) {
            if (!seenStudents.add(entry.studentId())) {
                throw new BusinessRuleException("Duplicate studentId in attendance payload: " + entry.studentId(), HttpStatus.BAD_REQUEST);
            }
        }

        // Verify all students are actively enrolled in offering
        Map<Long, EnrollmentDto> enrolledByStudentId = courseClient.getOfferingEnrollments(request.offeringId()).stream()
                .filter(e -> "ENROLLED".equalsIgnoreCase(e.status()))
                .collect(Collectors.toMap(EnrollmentDto::studentId, Function.identity(), (a, b) -> a));

        for (CreateSessionRequest.RecordEntry entry : request.records()) {
            if (!enrolledByStudentId.containsKey(entry.studentId())) {
                throw new BusinessRuleException("Student " + entry.studentId() + " is not actively enrolled in offering " + request.offeringId(), HttpStatus.BAD_REQUEST);
            }
        }

        AttendanceSession session = new AttendanceSession();
        session.setOfferingId(request.offeringId());
        session.setFacultyId(resolvedFacultyId);
        session.setSessionDate(request.sessionDate());
        session.setSlot(slot);
        session.setTopic(request.topic());
        AttendanceSession savedSession = sessionRepository.save(session);

        List<AttendanceRecord> savedRecords = new ArrayList<>();
        for (CreateSessionRequest.RecordEntry entry : request.records()) {
            EnrollmentDto enrollment = enrolledByStudentId.get(entry.studentId());
            AttendanceRecord rec = new AttendanceRecord();
            rec.setSession(savedSession);
            rec.setStudentId(entry.studentId());
            rec.setAuthUserId(enrollment.authUserId());
            rec.setStatus(entry.status());
            rec.setRemarks(entry.remarks());
            savedRecords.add(recordRepository.save(rec));
        }

        // Re-evaluate low-attendance alerts for ABSENT students
        OfferingDto offering = null;
        for (AttendanceRecord rec : savedRecords) {
            if (rec.getStatus() == AttendanceStatus.ABSENT) {
                if (offering == null) {
                    offering = courseClient.getOfferingById(request.offeringId());
                }
                evaluateAndAlertIfLow(rec.getStudentId(), rec.getAuthUserId(), offering);
            }
        }

        return SessionResponse.from(savedSession, savedRecords);
    }

    @Transactional
    public SessionResponse.RecordDto updateRecord(Long recordId, UpdateRecordRequest request, Long callerAuthUserId, boolean isAdmin) {
        AttendanceRecord rec = recordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance record not found with id: " + recordId));
        Long offeringId = rec.getSession().getOfferingId();
        verifyFacultyOrAdmin(offeringId, callerAuthUserId, isAdmin, null);

        rec.setStatus(request.status());
        rec.setRemarks(request.remarks());
        AttendanceRecord saved = recordRepository.save(rec);

        if (saved.getStatus() == AttendanceStatus.ABSENT) {
            OfferingDto offering = courseClient.getOfferingById(offeringId);
            evaluateAndAlertIfLow(saved.getStudentId(), saved.getAuthUserId(), offering);
        }

        return SessionResponse.RecordDto.from(saved);
    }

    @Transactional(readOnly = true)
    public SessionResponse getSession(Long sessionId, Long callerAuthUserId, boolean isAdmin) {
        AttendanceSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance session not found with id: " + sessionId));
        verifyFacultyOrAdmin(session.getOfferingId(), callerAuthUserId, isAdmin, null);
        return SessionResponse.from(session, recordRepository.findBySessionId(sessionId));
    }

    @Transactional(readOnly = true)
    public OfferingAttendanceOverviewResponse getOfferingOverview(Long offeringId, Long callerAuthUserId, boolean isAdmin) {
        verifyFacultyOrAdmin(offeringId, callerAuthUserId, isAdmin, null);
        List<AttendanceSession> sessions = sessionRepository.findByOfferingIdOrderBySessionDateDesc(offeringId);
        List<AttendanceRecord> allRecords = recordRepository.findBySessionOfferingId(offeringId);

        Map<Long, List<AttendanceRecord>> recordsBySession = allRecords.stream()
                .collect(Collectors.groupingBy(r -> r.getSession().getId()));
        List<SessionResponse> sessionResponses = sessions.stream()
                .map(s -> SessionResponse.from(s, recordsBySession.getOrDefault(s.getId(), List.of())))
                .toList();

        Map<Long, List<AttendanceRecord>> recordsByStudent = allRecords.stream()
                .collect(Collectors.groupingBy(AttendanceRecord::getStudentId));
        List<OfferingAttendanceOverviewResponse.StudentStat> stats = recordsByStudent.entrySet().stream()
                .map(e -> {
                    long total = e.getValue().size();
                    long attended = countAttended(e.getValue());
                    double pct = calculatePercentage(attended, total);
                    boolean below = total > 0 && pct < lowThreshold;
                    return new OfferingAttendanceOverviewResponse.StudentStat(e.getKey(), attended, total, pct, below);
                })
                .toList();

        return new OfferingAttendanceOverviewResponse(offeringId, sessionResponses, stats);
    }

    @Transactional(readOnly = true)
    public StudentAttendanceSummaryResponse getMySummary() {
        StudentDto student = studentClient.getMyProfile();
        return buildStudentSummary(student.id());
    }

    @Transactional(readOnly = true)
    public StudentAttendanceSummaryResponse getStudentSummary(Long studentId, Long callerAuthUserId, boolean isAdminOrFaculty) {
        verifyStudentOrStaff(studentId, isAdminOrFaculty);
        return buildStudentSummary(studentId);
    }

    @Transactional(readOnly = true)
    public List<OfferingAttendanceOverviewResponse.HistoryItem> getStudentOfferingHistory(
            Long studentId,
            Long offeringId,
            boolean isAdminOrFaculty
    ) {
        verifyStudentOrStaff(studentId, isAdminOrFaculty);
        return recordRepository.findByStudentIdAndSessionOfferingIdOrderBySessionSessionDateDesc(studentId, offeringId)
                .stream()
                .map(r -> new OfferingAttendanceOverviewResponse.HistoryItem(
                        r.getId(),
                        r.getSession().getId(),
                        r.getSession().getSessionDate(),
                        r.getSession().getSlot(),
                        r.getSession().getTopic(),
                        r.getStatus(),
                        r.getRemarks()
                ))
                .toList();
    }

    private StudentAttendanceSummaryResponse buildStudentSummary(Long studentId) {
        List<AttendanceRecord> records = recordRepository.findByStudentId(studentId);
        if (records.isEmpty()) {
            return new StudentAttendanceSummaryResponse(studentId, 0L, 0L, 0.0, lowThreshold, List.of());
        }

        Map<Long, List<AttendanceRecord>> byOffering = records.stream()
                .collect(Collectors.groupingBy(r -> r.getSession().getOfferingId()));

        String idsCsv = byOffering.keySet().stream().map(String::valueOf).collect(Collectors.joining(","));
        Map<Long, OfferingDto> offeringsById = courseClient.getOfferingsByIds(idsCsv).stream()
                .collect(Collectors.toMap(OfferingDto::id, Function.identity(), (a, b) -> a));

        List<StudentAttendanceSummaryResponse.OfferingBreakdown> breakdowns = new ArrayList<>();
        long grandAttended = 0;
        long grandTotal = 0;

        for (Map.Entry<Long, List<AttendanceRecord>> entry : byOffering.entrySet()) {
            Long offeringId = entry.getKey();
            long total = entry.getValue().size();
            long attended = countAttended(entry.getValue());
            double pct = calculatePercentage(attended, total);
            boolean below = total > 0 && pct < lowThreshold;
            OfferingDto dto = offeringsById.get(offeringId);
            breakdowns.add(new StudentAttendanceSummaryResponse.OfferingBreakdown(
                    offeringId,
                    dto != null ? dto.courseCode() : null,
                    dto != null ? dto.courseTitle() : null,
                    attended,
                    total,
                    pct,
                    below
            ));
            grandAttended += attended;
            grandTotal += total;
        }

        return new StudentAttendanceSummaryResponse(
                studentId,
                grandAttended,
                grandTotal,
                calculatePercentage(grandAttended, grandTotal),
                lowThreshold,
                breakdowns
        );
    }

    private void evaluateAndAlertIfLow(Long studentId, Long authUserId, OfferingDto offering) {
        List<AttendanceRecord> history = recordRepository
                .findByStudentIdAndSessionOfferingIdOrderBySessionSessionDateDesc(studentId, offering.id());
        long total = history.size();
        if (total == 0) {
            return;
        }
        long attended = countAttended(history);
        double pct = calculatePercentage(attended, total);
        if (pct >= lowThreshold) {
            return;
        }

        LocalDate today = LocalDate.now();
        BigDecimal pctBd = BigDecimal.valueOf(pct).setScale(2, RoundingMode.HALF_UP);
        Optional<AttendanceAlertLog> existingOpt = alertLogRepository.findByStudentIdAndOfferingId(studentId, offering.id());
        if (existingOpt.isPresent()) {
            AttendanceAlertLog log = existingOpt.get();
            if (today.equals(log.getLastAlertDate()) && pctBd.compareTo(log.getLastPercentage()) >= 0) {
                return;
            }
            log.setLastAlertDate(today);
            log.setLastPercentage(pctBd);
            alertLogRepository.save(log);
        } else {
            AttendanceAlertLog log = new AttendanceAlertLog();
            log.setStudentId(studentId);
            log.setOfferingId(offering.id());
            log.setLastAlertDate(today);
            log.setLastPercentage(pctBd);
            alertLogRepository.save(log);
        }

        AttendanceLowEvent event = new AttendanceLowEvent(
                studentId,
                authUserId,
                offering.id(),
                offering.courseCode(),
                offering.courseTitle(),
                attended,
                total,
                pct,
                lowThreshold
        );
        publishAfterCommit(event);
    }

    private void publishAfterCommit(AttendanceLowEvent event) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    eventProducer.publishAttendanceLow(event);
                }
            });
        } else {
            eventProducer.publishAttendanceLow(event);
        }
    }

    private Long verifyFacultyOrAdmin(Long offeringId, Long callerAuthUserId, boolean isAdmin, Long requestedFacultyId) {
        if (isAdmin) {
            return requestedFacultyId != null ? requestedFacultyId : 0L;
        }
        AssignmentCheckDto check = facultyClient.checkAssignment(offeringId, callerAuthUserId);
        if (check == null || !check.assigned()) {
            throw new AccessDeniedException("Faculty is not assigned to offering " + offeringId);
        }
        return check.facultyId();
    }

    private void verifyStudentOrStaff(Long studentId, boolean isAdminOrFaculty) {
        if (!isAdminOrFaculty) {
            StudentDto me = studentClient.getMyProfile();
            if (!me.id().equals(studentId)) {
                throw new AccessDeniedException("Students can only view their own attendance");
            }
        }
    }

    public static long countAttended(List<AttendanceRecord> records) {
        return records.stream()
                .filter(r -> r.getStatus() == AttendanceStatus.PRESENT || r.getStatus() == AttendanceStatus.EXCUSED)
                .count();
    }

    public static double calculatePercentage(long attended, long total) {
        if (total == 0) {
            return 0.0;
        }
        return BigDecimal.valueOf((attended * 100.0) / total)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    public static boolean isAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> RoleConstants.ROLE_ADMIN.equals(a.getAuthority()));
    }

    public static boolean isAdminOrFaculty(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> RoleConstants.ROLE_ADMIN.equals(a.getAuthority())
                        || RoleConstants.ROLE_FACULTY.equals(a.getAuthority()));
    }
}

