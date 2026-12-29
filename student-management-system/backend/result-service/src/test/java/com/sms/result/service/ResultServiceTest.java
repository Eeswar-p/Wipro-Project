package com.sms.result.service;

import com.sms.common.event.ResultPublishedEvent;
import com.sms.common.exception.BusinessRuleException;
import com.sms.common.exception.ConflictException;
import com.sms.result.client.CourseClient;
import com.sms.result.client.FacultyClient;
import com.sms.result.client.StudentClient;
import com.sms.result.config.GradingProperties;
import com.sms.result.dto.*;
import com.sms.result.entity.ExamResult;
import com.sms.result.entity.ResultStatus;
import com.sms.result.entity.SemesterSummary;
import com.sms.result.kafka.ResultEventProducer;
import com.sms.result.repository.ExamResultRepository;
import com.sms.result.repository.SemesterSummaryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResultServiceTest {

    @Mock
    private ExamResultRepository resultRepository;

    @Mock
    private SemesterSummaryRepository summaryRepository;

    @Mock
    private CourseClient courseClient;

    @Mock
    private FacultyClient facultyClient;

    @Mock
    private StudentClient studentClient;

    private List<ResultPublishedEvent> publishedEvents;
    private ResultService resultService;

    private OfferingDto sampleOffering;
    private CourseDto sampleCourse;

    @BeforeEach
    void setUp() {
        publishedEvents = new ArrayList<>();
        ResultEventProducer stubProducer = new ResultEventProducer(null) {
            @Override
            public void publishResultPublished(ResultPublishedEvent payload) {
                publishedEvents.add(payload);
            }
        };
        GradingProperties props = new GradingProperties();
        resultService = new ResultService(
                resultRepository,
                summaryRepository,
                new GradeCalculator(props),
                props,
                courseClient,
                facultyClient,
                studentClient,
                stubProducer
        );
        sampleOffering = new OfferingDto(100L, 10L, "CS101", "Intro to CS", "2026-FALL", "A");
        sampleCourse = new CourseDto(10L, 1L, "CS101", "Intro to CS", 4, 1);
    }

    @Test
    void enterInternalMarks_outOfRange_throwsBadRequest() {
        when(facultyClient.checkAssignment(100L, 30L)).thenReturn(new AssignmentCheckDto(true, 3L));
        when(courseClient.getOfferingById(100L)).thenReturn(sampleOffering);
        when(courseClient.getCourseById(10L)).thenReturn(sampleCourse);
        when(courseClient.getOfferingEnrollments(100L)).thenReturn(List.of(new EnrollmentDto(1L, 5L, 50L, 100L, "ENROLLED")));

        MarksBatchRequest req = new MarksBatchRequest(100L, List.of(new MarksBatchRequest.MarkEntry(5L, BigDecimal.valueOf(45))));
        assertThatThrownBy(() -> resultService.enterInternalMarks(req, 30L, false))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void enterInternalMarks_unassignedFaculty_throwsAccessDenied() {
        when(facultyClient.checkAssignment(100L, 99L)).thenReturn(new AssignmentCheckDto(false, null));

        MarksBatchRequest req = new MarksBatchRequest(100L, List.of(new MarksBatchRequest.MarkEntry(5L, BigDecimal.valueOf(30))));
        assertThatThrownBy(() -> resultService.enterInternalMarks(req, 99L, false))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void updateDraftResult_publishedRow_throwsConflict() {
        ExamResult published = new ExamResult();
        published.setId(1L);
        published.setOfferingId(100L);
        published.setStatus(ResultStatus.PUBLISHED);
        when(resultRepository.findById(1L)).thenReturn(Optional.of(published));

        assertThatThrownBy(() -> resultService.updateDraftResult(1L, new UpdateResultRequest(BigDecimal.TEN, null), 1L, true))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void getMySemesterResults_hidesDraftRows() {
        when(studentClient.getMyProfile()).thenReturn(new StudentDto(5L, 50L, "R1", "Alice", "a@sms.local"));
        when(resultRepository.findByStudentIdAndSemesterAndStatus(5L, 1, ResultStatus.PUBLISHED)).thenReturn(List.of());

        assertThat(resultService.getMySemesterResults(1)).isEmpty();
    }

    @Test
    void publishResults_incompleteMarks_throwsUnprocessableEntity() {
        ExamResult incomplete = new ExamResult();
        incomplete.setStudentId(5L);
        incomplete.setOfferingId(100L);
        incomplete.setStatus(ResultStatus.DRAFT);
        incomplete.setInternalMarks(BigDecimal.valueOf(30));
        incomplete.setExternalMarks(null);

        when(resultRepository.findByAcademicTermAndSemester("2026-FALL", 1)).thenReturn(List.of(incomplete));

        assertThatThrownBy(() -> resultService.publishResults(new PublishResultsRequest("2026-FALL", 1, null)))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void publishResults_completeDrafts_calculatesSgpaCgpaAndEmitsOneEventPerStudent() {
        ExamResult draft = new ExamResult();
        draft.setId(1L);
        draft.setStudentId(5L);
        draft.setAuthUserId(50L);
        draft.setOfferingId(100L);
        draft.setAcademicTerm("2026-FALL");
        draft.setSemester(1);
        draft.setCredits(4);
        draft.setCourseCode("CS101");
        draft.setCourseTitle("Intro to CS");
        draft.setInternalMarks(BigDecimal.valueOf(35));
        draft.setExternalMarks(BigDecimal.valueOf(50));
        draft.setStatus(ResultStatus.DRAFT);

        when(resultRepository.findByAcademicTermAndSemester("2026-FALL", 1)).thenReturn(List.of(draft));
        when(resultRepository.findByStudentIdAndSemesterAndStatus(5L, 1, ResultStatus.PUBLISHED)).thenReturn(List.of(draft));
        when(resultRepository.findByStudentIdAndStatusOrderBySemesterAsc(5L, ResultStatus.PUBLISHED)).thenReturn(List.of(draft));
        when(summaryRepository.findByStudentIdAndSemesterAndAcademicTerm(5L, 1, "2026-FALL")).thenReturn(Optional.empty());
        when(summaryRepository.save(any(SemesterSummary.class))).thenAnswer(inv -> inv.getArgument(0));

        TransactionSynchronizationManager.initSynchronization();
        try {
            List<SemesterSummaryResponse> summaries = resultService.publishResults(new PublishResultsRequest("2026-FALL", 1, null));
            assertThat(summaries).hasSize(1);
            assertThat(summaries.get(0).sgpa()).isEqualByComparingTo("9.00");
            assertThat(summaries.get(0).cgpa()).isEqualByComparingTo("9.00");
            assertThat(publishedEvents).isEmpty();

            for (TransactionSynchronization sync : TransactionSynchronizationManager.getSynchronizations()) {
                sync.afterCommit();
            }
            assertThat(publishedEvents).hasSize(1);
            assertThat(publishedEvents.get(0).studentId()).isEqualTo(5L);
            assertThat(publishedEvents.get(0).sgpa()).isEqualByComparingTo("9.00");
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void getDepartmentSummary_aggregatesCorrectly() {
        ExamResult r1 = new ExamResult();
        r1.setStudentId(5L);
        r1.setCredits(4);
        r1.setGrade("A+");
        r1.setGradePoint(9);

        ExamResult r2 = new ExamResult();
        r2.setStudentId(6L);
        r2.setCredits(4);
        r2.setGrade("F");
        r2.setGradePoint(0);

        when(courseClient.listOfferings(1L, "2026-FALL", 1)).thenReturn(List.of(sampleOffering));
        when(resultRepository.findByOfferingIdInAndStatus(List.of(100L), ResultStatus.PUBLISHED)).thenReturn(List.of(r1, r2));

        var summary = resultService.getDepartmentSummary(1L, "2026-FALL", 1);
        assertThat(summary.studentCount()).isEqualTo(2);
        assertThat(summary.passCount()).isEqualTo(1);
        assertThat(summary.failCount()).isEqualTo(1);
        assertThat(summary.passPercentage()).isEqualTo(50.0);
        assertThat(summary.averageSgpa()).isEqualByComparingTo("4.50");
        assertThat(summary.highestSgpa()).isEqualByComparingTo("9.00");
        assertThat(summary.gradeDistribution()).containsEntry("A+", 1L).containsEntry("F", 1L);
    }
}

