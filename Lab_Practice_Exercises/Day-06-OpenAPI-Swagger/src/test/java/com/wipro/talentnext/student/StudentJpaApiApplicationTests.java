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
    void shouldGetAllStudents() throws Exception {
        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentName").value("Aarav Sharma"));
    }

    @Test
    void shouldCreateAndRetrieveStudent() throws Exception {
        String body = "{\"studentName\":\"Rohan Verma\",\"department\":\"IT\",\"email\":\"rohan@example.com\",\"marks\":94.0}";
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentName").value("Rohan Verma"));
    }

    @Test
    void shouldUpdateAndDeleteStudent() throws Exception {
        String updateBody = "{\"studentName\":\"Aarav Updated\",\"department\":\"CSE\",\"email\":\"aarav.sharma@example.com\",\"marks\":95.0}";
        mockMvc.perform(put("/students/" + savedId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentName").value("Aarav Updated"));

        mockMvc.perform(delete("/students/" + savedId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/students/" + savedId))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldExposeOpenApiSpecAndSwaggerUi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Student Management REST API"))
                .andExpect(jsonPath("$.paths['/students']").exists())
                .andExpect(jsonPath("$.components.schemas.Student").exists());
    }
}
