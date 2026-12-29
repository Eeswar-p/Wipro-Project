package com.sms.faculty.service;

import com.sms.common.exception.BusinessRuleException;
import com.sms.common.exception.ConflictException;
import com.sms.faculty.client.CourseClient;
import com.sms.faculty.dto.AssignOfferingRequest;
import com.sms.faculty.dto.AssignmentCheckResponse;
import com.sms.faculty.dto.FacultyAssignmentResponse;
import com.sms.faculty.dto.OfferingSummaryDto;
import com.sms.faculty.entity.Faculty;
import com.sms.faculty.entity.FacultyAssignment;
import com.sms.faculty.entity.FacultyStatus;
import com.sms.faculty.repository.FacultyAssignmentRepository;
import com.sms.faculty.repository.FacultyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FacultyServiceTest {

    @Mock
    private FacultyRepository facultyRepository;

    @Mock
    private FacultyAssignmentRepository assignmentRepository;

    @Mock
    private CourseClient courseClient;

    @InjectMocks
    private FacultyService facultyService;

    private Faculty sampleFaculty;
    private OfferingSummaryDto sampleOffering;

    @BeforeEach
    void setUp() {
        sampleFaculty = new Faculty();
        sampleFaculty.setId(3L);
        sampleFaculty.setAuthUserId(30L);
        sampleFaculty.setEmployeeCode("FAC-00030");
        sampleFaculty.setFullName("Prof Bob");
        sampleFaculty.setEmail("bob@sms.local");
        sampleFaculty.setStatus(FacultyStatus.ACTIVE);

        sampleOffering = new OfferingSummaryDto(101L, 11L, "CS101", "Intro to CS", "2026-FALL", "A", 60, 10, true);
    }

    @Test
    void assignOffering_verifiesCourseClientAndSaves() {
        when(facultyRepository.findById(3L)).thenReturn(Optional.of(sampleFaculty));
        when(assignmentRepository.existsByFacultyIdAndOfferingId(3L, 101L)).thenReturn(false);
        when(courseClient.getOfferingById(101L)).thenReturn(sampleOffering);
        when(assignmentRepository.save(any(FacultyAssignment.class))).thenAnswer(inv -> {
            FacultyAssignment a = inv.getArgument(0);
            a.setId(77L);
            return a;
        });

        FacultyAssignmentResponse res = facultyService.assignOffering(3L, new AssignOfferingRequest(101L, null));
        assertThat(res.id()).isEqualTo(77L);
        assertThat(res.academicTerm()).isEqualTo("2026-FALL");
        assertThat(res.offering().courseCode()).isEqualTo("CS101");
    }

    @Test
    void assignOffering_duplicateAssignment_throwsConflict() {
        when(facultyRepository.findById(3L)).thenReturn(Optional.of(sampleFaculty));
        when(assignmentRepository.existsByFacultyIdAndOfferingId(3L, 101L)).thenReturn(true);

        assertThatThrownBy(() -> facultyService.assignOffering(3L, new AssignOfferingRequest(101L, null)))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void assignOffering_inactiveFaculty_throwsBusinessRule() {
        sampleFaculty.setStatus(FacultyStatus.INACTIVE);
        when(facultyRepository.findById(3L)).thenReturn(Optional.of(sampleFaculty));

        assertThatThrownBy(() -> facultyService.assignOffering(3L, new AssignOfferingRequest(101L, null)))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void getMyAssignedCourses_enrichesWithCourseClient() {
        FacultyAssignment assignment = new FacultyAssignment();
        assignment.setId(77L);
        assignment.setFaculty(sampleFaculty);
        assignment.setOfferingId(101L);
        assignment.setAcademicTerm("2026-FALL");

        when(facultyRepository.findByAuthUserId(30L)).thenReturn(Optional.of(sampleFaculty));
        when(assignmentRepository.findByFacultyId(3L)).thenReturn(List.of(assignment));
        when(courseClient.getOfferingsByIds("101")).thenReturn(List.of(sampleOffering));

        List<FacultyAssignmentResponse> courses = facultyService.getMyAssignedCourses(30L);
        assertThat(courses).hasSize(1);
        assertThat(courses.get(0).offering().courseTitle()).isEqualTo("Intro to CS");
    }

    @Test
    void checkAssignment_returnsExpectedBooleanAndFacultyId() {
        when(facultyRepository.findByAuthUserId(30L)).thenReturn(Optional.of(sampleFaculty));
        when(assignmentRepository.existsByOfferingIdAndFacultyAuthUserId(101L, 30L)).thenReturn(true);

        AssignmentCheckResponse res = facultyService.checkAssignment(101L, 30L);
        assertThat(res.assigned()).isTrue();
        assertThat(res.facultyId()).isEqualTo(3L);
    }
}

