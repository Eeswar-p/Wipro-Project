package com.wipro.talentnext.student;

import com.wipro.talentnext.student.client.CourseClient;
import com.wipro.talentnext.student.client.StudentClient;
import com.wipro.talentnext.student.dto.CourseDTO;
import com.wipro.talentnext.student.dto.StudentDTO;
import com.wipro.talentnext.student.repository.MarksRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class StudentJpaApiApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MarksRepository marksRepository;

    @MockitoBean
    private StudentClient studentClient;

    @MockitoBean
    private CourseClient courseClient;

    @BeforeEach
    void setUp() {
        marksRepository.deleteAll();
    }

    @Test
    void shouldSaveAndAggregateMarksViaOpenFeign() throws Exception {
        when(studentClient.getStudentById(1L))
                .thenReturn(new StudentDTO(1L, "Aarav Sharma", "CSE", "aarav@example.com"));
        when(courseClient.getCourseById(1L))
                .thenReturn(new CourseDTO(1L, "Spring Cloud", 4));

        mockMvc.perform(post("/marks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":1,\"courseId\":1,\"score\":93.5}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.score").value(93.5));

        mockMvc.perform(get("/marks/student/1/details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].student.studentName").value("Aarav Sharma"))
                .andExpect(jsonPath("$[0].course.courseName").value("Spring Cloud"));
    }
}
