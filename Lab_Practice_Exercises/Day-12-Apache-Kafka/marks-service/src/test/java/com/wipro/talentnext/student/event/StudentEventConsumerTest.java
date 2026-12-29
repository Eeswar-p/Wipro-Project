package com.wipro.talentnext.student.event;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StudentEventConsumerTest {

    @Test
    void shouldConsumeAndStoreStudentRegistrationEvent() {
        StudentEventConsumer consumer = new StudentEventConsumer();
        String json = "{\"studentId\":1,\"studentName\":\"Aarav Sharma\",\"department\":\"CSE\"}";

        consumer.consumeStudentRegisteredEvent(json);

        assertThat(consumer.getReceivedEvents()).containsExactly(json);
    }
}
