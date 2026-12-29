package com.wipro.talentnext.student.event;

import com.wipro.talentnext.student.config.KafkaTopicConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class StudentEventProducer {

    private static final Logger log = LoggerFactory.getLogger(StudentEventProducer.class);
    private final KafkaTemplate<String, String> kafkaTemplate;

    public StudentEventProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishStudentRegistered(StudentRegisteredEvent event) {
        String payload = event.toJson();
        log.info("Publishing student registration event to topic '{}': {}", KafkaTopicConfig.STUDENT_EVENTS_TOPIC, payload);
        kafkaTemplate.send(KafkaTopicConfig.STUDENT_EVENTS_TOPIC, String.valueOf(event.studentId()), payload);
    }
}
