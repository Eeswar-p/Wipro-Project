package com.wipro.talentnext.student.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class StudentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(StudentEventConsumer.class);
    private final List<String> receivedEvents = new CopyOnWriteArrayList<>();

    @KafkaListener(topics = "student-events", groupId = "marks-service-group")
    public void consumeStudentRegisteredEvent(String message) {
        log.info("Received student registration event in Marks Service: {}", message);
        receivedEvents.add(message);
    }

    public List<String> getReceivedEvents() {
        return List.copyOf(receivedEvents);
    }
}
