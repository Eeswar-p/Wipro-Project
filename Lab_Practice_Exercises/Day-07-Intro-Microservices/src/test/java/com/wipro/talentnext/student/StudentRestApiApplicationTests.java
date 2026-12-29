package com.wipro.talentnext.student;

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
class StudentRestApiApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldExposeAllFourMonolithModules() throws Exception {
        mockMvc.perform(get("/departments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].departmentName").value("CSE"));

        mockMvc.perform(get("/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].courseName").value("Spring Boot"));

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentName").value("Aarav Sharma"));

        mockMvc.perform(get("/marks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].score").value(92.0));

        // Cross-module creation (Marks depends on Student + Course)
        mockMvc.perform(post("/marks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":1,\"courseId\":2,\"score\":95.5}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.score").value(95.5));
    }
}
