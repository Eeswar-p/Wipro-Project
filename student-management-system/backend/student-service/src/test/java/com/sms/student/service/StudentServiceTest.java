package com.sms.student.service;

import com.sms.common.dto.ApiPageResponse;
import com.sms.student.dto.AdminUpdateStudentRequest;
import com.sms.student.dto.StudentResponse;
import com.sms.student.dto.UpdateStudentContactRequest;
import com.sms.student.entity.AcademicStatus;
import com.sms.student.entity.Student;
import com.sms.student.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    private Student sampleStudent;

    @BeforeEach
    void setUp() {
        sampleStudent = new Student();
        sampleStudent.setId(5L);
        sampleStudent.setAuthUserId(50L);
        sampleStudent.setRollNumber("SMS2026-D1-00050");
        sampleStudent.setFullName("Alice Student");
        sampleStudent.setEmail("alice@sms.local");
        sampleStudent.setDepartmentId(1L);
        sampleStudent.setBatchYear(2026);
        sampleStudent.setCurrentSemester(1);
        sampleStudent.setAcademicStatus(AcademicStatus.ACTIVE);
    }

    @Test
    void getMyProfile_returnsStudent() {
        when(studentRepository.findByAuthUserId(50L)).thenReturn(Optional.of(sampleStudent));

        StudentResponse res = studentService.getMyProfile(50L);
        assertThat(res.rollNumber()).isEqualTo("SMS2026-D1-00050");
    }

    @Test
    void updateMyContact_updatesOnlyGuardianFields() {
        when(studentRepository.findByAuthUserId(50L)).thenReturn(Optional.of(sampleStudent));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        StudentResponse res = studentService.updateMyContact(50L, new UpdateStudentContactRequest("Bob Guardian", "9876543210"));
        assertThat(res.guardianName()).isEqualTo("Bob Guardian");
        assertThat(res.guardianPhone()).isEqualTo("9876543210");
        assertThat(res.rollNumber()).isEqualTo("SMS2026-D1-00050");
        assertThat(res.currentSemester()).isEqualTo(1);
        assertThat(res.academicStatus()).isEqualTo(AcademicStatus.ACTIVE);
    }

    @Test
    void getById_nonOwnerStudent_throwsAccessDenied() {
        when(studentRepository.findById(5L)).thenReturn(Optional.of(sampleStudent));

        assertThatThrownBy(() -> studentService.getById(5L, 999L, false))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void adminUpdateAndWithdraw_updatesMetadataAndStatus() {
        when(studentRepository.findById(5L)).thenReturn(Optional.of(sampleStudent));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        StudentResponse updated = studentService.adminUpdate(
                5L, new AdminUpdateStudentRequest(2L, 2026, 3, 12L, AcademicStatus.ACTIVE, null, null)
        );
        assertThat(updated.departmentId()).isEqualTo(2L);
        assertThat(updated.currentSemester()).isEqualTo(3);

        studentService.withdrawStudent(5L);
        assertThat(sampleStudent.getAcademicStatus()).isEqualTo(AcademicStatus.WITHDRAWN);
    }

    @Test
    void listStudents_returnsPaginatedResults() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Student> page = new PageImpl<>(List.of(sampleStudent), pageable, 1);
        when(studentRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        ApiPageResponse<StudentResponse> res = studentService.listStudents(1L, 2026, 1, AcademicStatus.ACTIVE, "alice", pageable);
        assertThat(res.content()).hasSize(1);
        assertThat(res.totalElements()).isEqualTo(1);
    }
}

