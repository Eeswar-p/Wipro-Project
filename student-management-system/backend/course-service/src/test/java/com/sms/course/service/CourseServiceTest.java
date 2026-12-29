package com.sms.course.service;

import com.sms.common.exception.ConflictException;
import com.sms.course.dto.*;
import com.sms.course.entity.Course;
import com.sms.course.entity.CourseOffering;
import com.sms.course.entity.Department;
import com.sms.course.repository.CourseOfferingRepository;
import com.sms.course.repository.CourseRepository;
import com.sms.course.repository.DepartmentRepository;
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
class CourseServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private CourseOfferingRepository offeringRepository;

    @InjectMocks
    private CourseService courseService;

    private Department sampleDept;
    private Course sampleCourse;
    private CourseOffering sampleOffering;

    @BeforeEach
    void setUp() {
        sampleDept = new Department();
        sampleDept.setId(1L);
        sampleDept.setCode("CSE");
        sampleDept.setName("Computer Science");

        sampleCourse = new Course();
        sampleCourse.setId(10L);
        sampleCourse.setDepartment(sampleDept);
        sampleCourse.setCode("CS101");
        sampleCourse.setTitle("Intro to CS");
        sampleCourse.setCredits(4);
        sampleCourse.setSemester(1);

        sampleOffering = new CourseOffering();
        sampleOffering.setId(100L);
        sampleOffering.setCourse(sampleCourse);
        sampleOffering.setAcademicTerm("2026-FALL");
        sampleOffering.setSection("A");
        sampleOffering.setMaxSeats(60);
        sampleOffering.setEnrolledCount(10);
        sampleOffering.setEnrollmentOpen(true);
    }

    @Test
    void createDepartment_duplicateCode_throwsConflict() {
        when(departmentRepository.existsByCodeIgnoreCase("CSE")).thenReturn(true);

        assertThatThrownBy(() -> courseService.createDepartment(new DepartmentRequest("cse", "Computer Science", null)))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void createCourse_savesSuccessfully() {
        when(courseRepository.existsByCodeIgnoreCase("CS101")).thenReturn(false);
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(sampleDept));
        when(courseRepository.save(any(Course.class))).thenAnswer(inv -> {
            Course c = inv.getArgument(0);
            c.setId(10L);
            return c;
        });

        CourseResponse res = courseService.createCourse(new CourseRequest(1L, "cs101", "Intro to CS", 4, 1, null));
        assertThat(res.code()).isEqualTo("CS101");
        assertThat(res.departmentCode()).isEqualTo("CSE");
    }

    @Test
    void listOfferings_withBatchIds_returnsMatchingOfferings() {
        when(offeringRepository.findByIdIn(List.of(100L))).thenReturn(List.of(sampleOffering));

        List<OfferingResponse> res = courseService.listOfferings(null, null, null, null, "100");
        assertThat(res).hasSize(1);
        assertThat(res.get(0).courseCode()).isEqualTo("CS101");
    }
}

