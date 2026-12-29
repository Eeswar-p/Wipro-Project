package com.sms.course.kafka;

import com.sms.common.constant.TopicConstants;
import com.sms.common.event.CourseEnrolledEvent;
import com.sms.common.event.EventEnvelope;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.MDC;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class CourseEventProducer {

    private final KafkaOperations<String, Object> kafkaTemplate;

    public CourseEventProducer(KafkaOperations<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishCourseEnrolled(CourseEnrolledEvent payload) {
        EventEnvelope<CourseEnrolledEvent> event = EventEnvelope.of("COURSE_ENROLLED", payload);
        ProducerRecord<String, Object> record = new ProducerRecord<>(
                TopicConstants.COURSE_ENROLLED,
                String.valueOf(payload.studentId()),
                event
        );
        String traceId = MDC.get("traceId");
        if (traceId != null && !traceId.isBlank()) {
            record.headers().add("X-Correlation-Id", traceId.getBytes(StandardCharsets.UTF_8));
        }
        kafkaTemplate.send(record);
    }
}
