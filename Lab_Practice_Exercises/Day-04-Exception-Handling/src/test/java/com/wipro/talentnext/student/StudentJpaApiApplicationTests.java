package com.wipro.talentnext.student;

import com.wipro.talentnext.student.entity.Student;
import com.wipro.talentnext.student.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class StudentJpaApiApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    private Long savedId;

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();
        Student s = studentRepository.save(new Student(null, "Aarav Sharma", "CSE", "aarav.sharma@example.com", 88.5));
        savedId = s.getStudentId();
    }

    @Test
    void shouldReturn404WhenStudentNotFound() throws Exception {
        mockMvc.perform(get("/students/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Student not found with ID: 999"));
    }

    @Test
    void shouldReturn409WhenDuplicateEmail() throws Exception {
        String duplicateJson = "{\"studentName\":\"Other\",\"department\":\"IT\",\"email\":\"aarav.sharma@example.com\",\"marks\":80}";
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Conflict"));
    }

    @Test
    void shouldReturn400WhenInvalidMarksExceptionThrown() throws Exception {
        mockMvc.perform(patch("/students/" + savedId + "/marks").param("marks", "120"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Marks must be between 0 and 100. Provided: 120.0"));
    }

    @Test
    void shouldReturn400WhenValidationFails() throws Exception {
        String invalidJson = "{\"studentName\":\"\",\"department\":\"CSE\",\"email\":\"not-an-email\",\"marks\":150}";
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.fieldErrors.studentName").value("Student name cannot be empty"))
                .andExpect(jsonPath("$.fieldErrors.email").value("Email must be valid"))
                .andExpect(jsonPath("$.fieldErrors.marks").value("Marks must be between 0 and 100"));
    }
}
