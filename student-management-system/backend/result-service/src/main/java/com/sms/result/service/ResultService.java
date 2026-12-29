package com.sms.result.service;

import com.sms.common.constant.RoleConstants;
import com.sms.common.event.ResultPublishedEvent;
import com.sms.common.exception.BusinessRuleException;
import com.sms.common.exception.ConflictException;
import com.sms.common.exception.ResourceNotFoundException;
import com.sms.result.client.CourseClient;
import com.sms.result.client.FacultyClient;
import com.sms.result.client.StudentClient;
import com.sms.result.config.GradingProperties;
import com.sms.result.dto.*;
import com.sms.result.entity.ExamResult;
import com.sms.result.entity.ResultOutcome;
import com.sms.result.entity.ResultStatus;
import com.sms.result.entity.SemesterSummary;
import com.sms.result.kafka.ResultEventProducer;
import com.sms.result.repository.ExamResultRepository;
import com.sms.result.repository.SemesterSummaryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ResultService {

    private final ExamResultRepository resultRepository;
    private final SemesterSummaryRepository summaryRepository;
    private final GradeCalculator gradeCalculator;
    private final GradingProperties gradingProperties;
    private final CourseClient courseClient;
    private final FacultyClient facultyClient;
    private final StudentClient studentClient;
    private final ResultEventProducer eventProducer;

    public ResultService(
            ExamResultRepository resultRepository,
            SemesterSummaryRepository summaryRepository,
            GradeCalculator gradeCalculator,
            GradingProperties gradingProperties,
            CourseClient courseClient,
            FacultyClient facultyClient,
            StudentClient studentClient,
            ResultEventProducer eventProducer
    ) {
        this.resultRepository = resultRepository;
        this.summaryRepository = summaryRepository;
        this.gradeCalculator = gradeCalculator;
        this.gradingProperties = gradingProperties;
        this.courseClient = courseClient;
        this.facultyClient = facultyClient;
        this.studentClient = studentClient;
        this.eventProducer = eventProducer;
    }

    @Transactional
    public List<ExamResultResponse> enterInternalMarks(MarksBatchRequest request, Long callerAuthUserId, boolean isAdmin) {
        return enterMarks(request, true, callerAuthUserId, isAdmin);
    }

    @Transactional
    public List<ExamResultResponse> enterExternalMarks(MarksBatchRequest request, Long callerAuthUserId, boolean isAdmin) {
        return enterMarks(request, false, callerAuthUserId, isAdmin);
    }

    @Transactional
    public ExamResultResponse updateDraftResult(Long resultId, UpdateResultRequest request, Long callerAuthUserId, boolean isAdmin) {
        ExamResult result = resultRepository.findById(resultId)
                .orElseThrow(() -> new ResourceNotFoundException("Result not found with id: " + resultId));
        verifyFacultyOrAdmin(result.getOfferingId(), callerAuthUserId, isAdmin);
        if (result.getStatus() == ResultStatus.PUBLISHED) {
            throw new ConflictException("Published results cannot be modified");
        }
        if (request.internalMarks() != null) {
            validateBounds(request.internalMarks(), gradingProperties.getMaxInternal(), "internalMarks");
            result.setInternalMarks(request.internalMarks());
        }
        if (request.externalMarks() != null) {
            validateBounds(request.externalMarks(), gradingProperties.getMaxExternal(), "externalMarks");
            result.setExternalMarks(request.externalMarks());
        }
        result.setEnteredByAuthUserId(callerAuthUserId);
        recomputeIfComplete(result);
        return ExamResultResponse.from(resultRepository.save(result));
    }

    @Transactional
    public List<SemesterSummaryResponse> publishResults(PublishResultsRequest request) {
        List<ExamResult> targets = (request.offeringId() != null)
                ? resultRepository.findByAcademicTermAndSemesterAndOfferingId(request.academicTerm().trim(), request.semester(), request.offeringId())
                : resultRepository.findByAcademicTermAndSemester(request.academicTerm().trim(), request.semester());

        List<ExamResult> drafts = targets.stream()
                .filter(r -> r.getStatus() == ResultStatus.DRAFT)
                .toList();
        if (drafts.isEmpty()) {
            throw new ResourceNotFoundException("No DRAFT results found for term=" + request.academicTerm() + ", semester=" + request.semester());
        }

        List<String> incomplete = drafts.stream()
                .filter(r -> r.getInternalMarks() == null || r.getExternalMarks() == null)
                .map(r -> "studentId=" + r.getStudentId() + "/offeringId=" + r.getOfferingId())
                .toList();
        if (!incomplete.isEmpty()) {
            throw new BusinessRuleException(
                    "Cannot publish incomplete results missing internal or external marks: " + String.join(", ", incomplete),
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "INCOMPLETE_MARKS"
            );
        }

        Instant now = Instant.now();
        for (ExamResult draft : drafts) {
            recomputeIfComplete(draft);
            draft.setStatus(ResultStatus.PUBLISHED);
            draft.setPublishedAt(now);
        }
        resultRepository.saveAll(drafts);

        Map<Long, List<ExamResult>> draftsByStudent = drafts.stream()
                .collect(Collectors.groupingBy(ExamResult::getStudentId));

        List<SemesterSummaryResponse> summaries = new ArrayList<>();
        List<ResultPublishedEvent> eventsToPublish = new ArrayList<>();

        for (Map.Entry<Long, List<ExamResult>> entry : draftsByStudent.entrySet()) {
            Long studentId = entry.getKey();
            List<ExamResult> semResults = resultRepository.findByStudentIdAndSemesterAndStatus(
                    studentId, request.semester(), ResultStatus.PUBLISHED
            );
            List<ExamResult> allPublished = resultRepository.findByStudentIdAndStatusOrderBySemesterAsc(
                    studentId, ResultStatus.PUBLISHED
            );

            int totalCredits = semResults.stream().mapToInt(ExamResult::getCredits).sum();
            int earnedCredits = gradeCalculator.calculateEarnedCredits(semResults);
            BigDecimal sgpa = gradeCalculator.calculateGpa(semResults);
            BigDecimal cgpa = gradeCalculator.calculateGpa(allPublished);
            boolean anyFail = semResults.stream().anyMatch(r -> "F".equals(r.getGrade()));
            ResultOutcome outcome = anyFail ? ResultOutcome.FAIL : ResultOutcome.PASS;
            Long authUserId = entry.getValue().get(0).getAuthUserId();

            SemesterSummary summary = summaryRepository
                    .findByStudentIdAndSemesterAndAcademicTerm(studentId, request.semester(), request.academicTerm().trim())
                    .orElseGet(SemesterSummary::new);
            summary.setStudentId(studentId);
            summary.setAuthUserId(authUserId);
            summary.setSemester(request.semester());
            summary.setAcademicTerm(request.academicTerm().trim());
            summary.setTotalCredits(totalCredits);
            summary.setEarnedCredits(earnedCredits);
            summary.setSgpa(sgpa);
            summary.setCgpa(cgpa);
            summary.setResultStatus(outcome);
            summary.setPublishedAt(now);
            SemesterSummary savedSummary = summaryRepository.save(summary);

            summaries.add(SemesterSummaryResponse.from(
                    savedSummary,
                    semResults.stream().map(ExamResultResponse::from).toList()
            ));
            eventsToPublish.add(new ResultPublishedEvent(
                    studentId,
                    authUserId,
                    request.academicTerm().trim(),
                    request.semester(),
                    sgpa,
                    cgpa,
                    semResults.size()
            ));
        }

        publishAfterCommit(eventsToPublish);
        return summaries;
    }

    @Transactional(readOnly = true)
    public List<ExamResultResponse> getMySemesterResults(int semester) {
        StudentDto me = studentClient.getMyProfile();
        return resultRepository.findByStudentIdAndSemesterAndStatus(me.id(), semester, ResultStatus.PUBLISHED)
                .stream().map(ExamResultResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public TranscriptResponse getMyTranscript() {
        StudentDto me = studentClient.getMyProfile();
        return buildPublishedTranscript(me.id());
    }

    @Transactional(readOnly = true)
    public List<ExamResultResponse> getStudentSemesterResults(
            Long studentId,
            int semester,
            Long callerAuthUserId,
            boolean isAdmin,
            boolean isFaculty
    ) {
        if (!isAdmin && !isFaculty) {
            StudentDto me = studentClient.getMyProfile();
            if (!me.id().equals(studentId)) {
                throw new AccessDeniedException("Students can only view their own results");
            }
            return resultRepository.findByStudentIdAndSemesterAndStatus(studentId, semester, ResultStatus.PUBLISHED)
                    .stream().map(ExamResultResponse::from).toList();
        }
        if (isAdmin) {
            return resultRepository.findByStudentIdAndSemester(studentId, semester)
                    .stream().map(ExamResultResponse::from).toList();
        }
        return filterForFaculty(resultRepository.findByStudentIdAndSemester(studentId, semester), callerAuthUserId);
    }

    @Transactional(readOnly = true)
    public TranscriptResponse getStudentTranscript(
            Long studentId,
            Long callerAuthUserId,
            boolean isAdmin,
            boolean isFaculty
    ) {
        if (!isAdmin && !isFaculty) {
            StudentDto me = studentClient.getMyProfile();
            if (!me.id().equals(studentId)) {
                throw new AccessDeniedException("Students can only view their own transcript");
            }
            return buildPublishedTranscript(studentId);
        }
        List<ExamResult> results = isAdmin
                ? resultRepository.findByStudentIdOrderBySemesterAsc(studentId)
                : filterEntitiesForFaculty(resultRepository.findByStudentIdOrderBySemesterAsc(studentId), callerAuthUserId);
        List<SemesterSummaryResponse> summaries = summaryRepository.findByStudentIdOrderBySemesterAsc(studentId).stream()
                .map(s -> SemesterSummaryResponse.from(s, List.of()))
                .toList();
        BigDecimal cgpa = gradeCalculator.calculateGpa(
                results.stream().filter(r -> r.getStatus() == ResultStatus.PUBLISHED).toList()
        );
        return new TranscriptResponse(studentId, cgpa, summaries, results.stream().map(ExamResultResponse::from).toList());
    }

    @Transactional(readOnly = true)
    public List<ExamResultResponse> getOfferingResults(Long offeringId, Long callerAuthUserId, boolean isAdmin) {
        verifyFacultyOrAdmin(offeringId, callerAuthUserId, isAdmin);
        return resultRepository.findByOfferingId(offeringId).stream()
                .map(ExamResultResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TranscriptResponse.DepartmentSummaryResponse getDepartmentSummary(
            Long departmentId,
            String academicTerm,
            Integer semester
    ) {
        List<OfferingDto> offerings = courseClient.listOfferings(departmentId, academicTerm, semester);
        if (offerings.isEmpty()) {
            return new TranscriptResponse.DepartmentSummaryResponse(
                    departmentId, academicTerm, semester, 0, 0, 0, 0.0,
                    BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                    BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                    Map.of()
            );
        }
        List<Long> offeringIds = offerings.stream().map(OfferingDto::id).toList();
        List<ExamResult> published = resultRepository.findByOfferingIdInAndStatus(offeringIds, ResultStatus.PUBLISHED);
        if (published.isEmpty()) {
            return new TranscriptResponse.DepartmentSummaryResponse(
                    departmentId, academicTerm, semester, 0, 0, 0, 0.0,
                    BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                    BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                    Map.of()
            );
        }

        Map<Long, List<ExamResult>> byStudent = published.stream().collect(Collectors.groupingBy(ExamResult::getStudentId));
        long studentCount = byStudent.size();
        long passCount = 0;
        long failCount = 0;
        List<BigDecimal> sgpas = new ArrayList<>();

        for (List<ExamResult> studentResults : byStudent.values()) {
            boolean failed = studentResults.stream().anyMatch(r -> "F".equals(r.getGrade()));
            if (failed) failCount++; else passCount++;
            sgpas.add(gradeCalculator.calculateGpa(studentResults));
        }

        double passPct = BigDecimal.valueOf((passCount * 100.0) / studentCount)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
        BigDecimal avgSgpa = sgpas.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(studentCount), 2, RoundingMode.HALF_UP);
        BigDecimal highestSgpa = sgpas.stream().max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);

        Map<String, Long> gradeDist = published.stream()
                .filter(r -> r.getGrade() != null)
                .collect(Collectors.groupingBy(ExamResult::getGrade, Collectors.counting()));

        return new TranscriptResponse.DepartmentSummaryResponse(
                departmentId, academicTerm, semester, studentCount, passCount, failCount, passPct, avgSgpa, highestSgpa, gradeDist
        );
    }

    private List<ExamResultResponse> enterMarks(MarksBatchRequest request, boolean isInternal, Long callerAuthUserId, boolean isAdmin) {
        verifyFacultyOrAdmin(request.offeringId(), callerAuthUserId, isAdmin);
        BigDecimal maxAllowed = isInternal ? gradingProperties.getMaxInternal() : gradingProperties.getMaxExternal();

        OfferingDto offering = courseClient.getOfferingById(request.offeringId());
        CourseDto course = courseClient.getCourseById(offering.courseId());
        Map<Long, EnrollmentDto> enrolled = courseClient.getOfferingEnrollments(request.offeringId()).stream()
                .filter(e -> "ENROLLED".equalsIgnoreCase(e.status()))
                .collect(Collectors.toMap(EnrollmentDto::studentId, Function.identity(), (a, b) -> a));

        List<ExamResult> savedList = new ArrayList<>();
        for (MarksBatchRequest.MarkEntry entry : request.entries()) {
            validateBounds(entry.marks(), maxAllowed, isInternal ? "internalMarks" : "externalMarks");
            EnrollmentDto enrollment = enrolled.get(entry.studentId());
            if (enrollment == null) {
                throw new BusinessRuleException("Student " + entry.studentId() + " is not enrolled in offering " + request.offeringId(), HttpStatus.BAD_REQUEST);
            }

            ExamResult result = resultRepository
                    .findByStudentIdAndOfferingIdAndAcademicTerm(entry.studentId(), request.offeringId(), offering.academicTerm())
                    .orElseGet(() -> {
                        ExamResult r = new ExamResult();
                        r.setStudentId(entry.studentId());
                        r.setAuthUserId(enrollment.authUserId());
                        r.setOfferingId(offering.id());
                        r.setAcademicTerm(offering.academicTerm());
                        r.setSemester(course.semester());
                        r.setCredits(course.credits());
                        r.setCourseCode(course.code());
                        r.setCourseTitle(course.title());
                        r.setStatus(ResultStatus.DRAFT);
                        return r;
                    });

            if (result.getStatus() == ResultStatus.PUBLISHED) {
                throw new ConflictException("Result is already PUBLISHED for studentId=" + entry.studentId());
            }

            if (isInternal) {
                result.setInternalMarks(entry.marks());
            } else {
                result.setExternalMarks(entry.marks());
            }
            result.setEnteredByAuthUserId(callerAuthUserId);
            recomputeIfComplete(result);
            savedList.add(resultRepository.save(result));
        }
        return savedList.stream().map(ExamResultResponse::from).toList();
    }

    private TranscriptResponse buildPublishedTranscript(Long studentId) {
        List<ExamResult> published = resultRepository.findByStudentIdAndStatusOrderBySemesterAsc(studentId, ResultStatus.PUBLISHED);
        List<SemesterSummaryResponse> summaries = summaryRepository.findByStudentIdOrderBySemesterAsc(studentId).stream()
                .map(s -> SemesterSummaryResponse.from(s, List.of()))
                .toList();
        BigDecimal cgpa = gradeCalculator.calculateGpa(published);
        return new TranscriptResponse(studentId, cgpa, summaries, published.stream().map(ExamResultResponse::from).toList());
    }

    private List<ExamResultResponse> filterForFaculty(List<ExamResult> results, Long facultyAuthUserId) {
        return filterEntitiesForFaculty(results, facultyAuthUserId).stream().map(ExamResultResponse::from).toList();
    }

    private List<ExamResult> filterEntitiesForFaculty(List<ExamResult> results, Long facultyAuthUserId) {
        Map<Long, Boolean> assignedCache = new HashMap<>();
        return results.stream()
                .filter(r -> r.getStatus() == ResultStatus.PUBLISHED || assignedCache.computeIfAbsent(
                        r.getOfferingId(),
                        oid -> {
                            AssignmentCheckDto check = facultyClient.checkAssignment(oid, facultyAuthUserId);
                            return check != null && check.assigned();
                        }
                ))
                .toList();
    }

    private void recomputeIfComplete(ExamResult result) {
        if (result.getInternalMarks() != null && result.getExternalMarks() != null) {
            GradeCalculator.GradeOutcome outcome = gradeCalculator.computeGrade(result.getInternalMarks(), result.getExternalMarks());
            result.setTotalMarks(outcome.totalMarks());
            result.setGrade(outcome.grade());
            result.setGradePoint(outcome.gradePoint());
        }
    }

    private void validateBounds(BigDecimal marks, BigDecimal maxAllowed, String fieldName) {
        if (marks.compareTo(BigDecimal.ZERO) < 0 || marks.compareTo(maxAllowed) > 0) {
            throw new BusinessRuleException(fieldName + " must be between 0 and " + maxAllowed, HttpStatus.BAD_REQUEST);
        }
    }

    private void verifyFacultyOrAdmin(Long offeringId, Long callerAuthUserId, boolean isAdmin) {
        if (!isAdmin) {
            AssignmentCheckDto check = facultyClient.checkAssignment(offeringId, callerAuthUserId);
            if (check == null || !check.assigned()) {
                throw new AccessDeniedException("Faculty is not assigned to offering " + offeringId);
            }
        }
    }

    private void publishAfterCommit(List<ResultPublishedEvent> events) {
        Runnable task = () -> events.forEach(eventProducer::publishResultPublished);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    task.run();
                }
            });
        } else {
            task.run();
        }
    }

    public static boolean isAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> RoleConstants.ROLE_ADMIN.equals(a.getAuthority()));
    }

    public static boolean isFaculty(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> RoleConstants.ROLE_FACULTY.equals(a.getAuthority()));
    }
}

