package com.wipro.talentnext.student.service;

import com.wipro.talentnext.student.entity.Student;
import com.wipro.talentnext.student.exception.StudentNotFoundException;
import com.wipro.talentnext.student.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    @Test
    void shouldCreateStudent() {
        Student input = new Student(null, "Aarav Sharma", "CSE", "aarav.sharma@example.com", 88.5);
        Student saved = new Student(1L, "Aarav Sharma", "CSE", "aarav.sharma@example.com", 88.5);

        when(studentRepository.existsByEmail("aarav.sharma@example.com")).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenReturn(saved);

        Student result = studentService.createStudent(input);

        assertThat(result.getStudentId()).isEqualTo(1L);
        assertThat(result.getStudentName()).isEqualTo("Aarav Sharma");
        verify(studentRepository, times(1)).existsByEmail("aarav.sharma@example.com");
        verify(studentRepository, times(1)).save(any(Student.class));
    }

    @Test
    void shouldRetrieveStudentById() {
        Student existing = new Student(1L, "Priya Nair", "ECE", "priya.nair@example.com", 91.0);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));

        Student result = studentService.getStudentById(1L);

        assertThat(result.getStudentName()).isEqualTo("Priya Nair");
        assertThat(result.getDepartment()).isEqualTo("ECE");
        verify(studentRepository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowWhenStudentNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.getStudentById(99L))
                .isInstanceOf(StudentNotFoundException.class)
                .hasMessage("Student not found with ID: 99");

        verify(studentRepository, times(1)).findById(99L);
    }

    @Test
    void shouldDeleteStudent() {
        when(studentRepository.existsById(1L)).thenReturn(true);
        doNothing().when(studentRepository).deleteById(1L);

        studentService.deleteStudent(1L);

        verify(studentRepository, times(1)).existsById(1L);
        verify(studentRepository, times(1)).deleteById(1L);
    }
}
