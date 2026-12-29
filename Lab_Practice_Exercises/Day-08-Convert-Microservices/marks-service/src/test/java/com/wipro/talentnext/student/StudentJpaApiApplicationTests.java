package com.wipro.talentnext.student;

import com.wipro.talentnext.student.repository.MarksRepository;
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
    private MarksRepository marksRepository;

    @BeforeEach
    void setUp() {
        marksRepository.deleteAll();
    }

    @Test
    void shouldSaveAndListMarks() throws Exception {
        mockMvc.perform(post("/marks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":1,\"courseId\":1,\"score\":93.5}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.score").value(93.5));

        mockMvc.perform(get("/marks/student/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].courseId").value(1));
    }
}
