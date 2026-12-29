package com.wipro.talentnext.student.event;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class StudentEventProducerTest {

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @InjectMocks
    private StudentEventProducer producer;

    @Test
    void shouldPublishStudentRegisteredEventToStudentEventsTopic() {
        StudentRegisteredEvent event = new StudentRegisteredEvent(1L, "Aarav Sharma", "CSE", "aarav@example.com", 88.5);
        producer.publishStudentRegistered(event);

        ArgumentCaptor<String> payloadCaptor = ArgumentCaptor.forClass(String.class);
        verify(kafkaTemplate).send(eq("student-events"), eq("1"), payloadCaptor.capture());
        assertThat(payloadCaptor.getValue())
                .contains("\"studentId\":1")
                .contains("\"studentName\":\"Aarav Sharma\"")
                .contains("\"department\":\"CSE\"");
    }
}
