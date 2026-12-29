package com.wipro.talentnext.student;

import com.wipro.talentnext.student.client.CourseClient;
import com.wipro.talentnext.student.dto.CourseDTO;
import com.wipro.talentnext.student.entity.Student;
import com.wipro.talentnext.student.repository.StudentRepository;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class StudentJpaApiApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @MockitoBean
    private CourseClient courseClient;

    private Long studentId;

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();
        Student s = studentRepository.save(new Student(null, "Aarav Sharma", "CSE", "aarav@example.com", 88.5));
        studentId = s.getStudentId();
        circuitBreakerRegistry.circuitBreaker("courseService").reset();
    }

    @Test
    void shouldTriggerFallbackAndTransitionStates() throws Exception {
        CircuitBreaker cb = circuitBreakerRegistry.circuitBreaker("courseService");
        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.CLOSED);

        // Simulate course-service failure (4 calls fill sliding window of size 4)
        when(courseClient.getCourseById(1L)).thenThrow(new RuntimeException("course-service down"));

        for (int i = 0; i < 4; i++) {
            mockMvc.perform(get("/students/" + studentId + "/course/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.fallback").value(true))
                    .andExpect(jsonPath("$.course.courseName").value("Course Service Temporarily Unavailable"));
        }

        // State should now be OPEN
        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.OPEN);
        mockMvc.perform(get("/students/circuit-breaker/state"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("OPEN"));

        // Transition to HALF_OPEN after wait duration and recover
        cb.transitionToHalfOpenState();
        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.HALF_OPEN);

        doReturn(new CourseDTO(1L, "Spring Cloud", 4)).when(courseClient).getCourseById(1L);
        for (int i = 0; i < 2; i++) {
            mockMvc.perform(get("/students/" + studentId + "/course/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.fallback").value(false))
                    .andExpect(jsonPath("$.course.courseName").value("Spring Cloud"));
        }

        // After 2 permitted successful calls in HALF_OPEN, state returns to CLOSED
        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.CLOSED);
    }
}
