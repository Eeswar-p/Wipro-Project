package com.sms.attendance.kafka;

import com.sms.common.constant.TopicConstants;
import com.sms.common.event.AttendanceLowEvent;
import com.sms.common.event.EventEnvelope;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.MDC;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class AttendanceEventProducer {

    private final KafkaOperations<String, Object> kafkaTemplate;

    public AttendanceEventProducer(KafkaOperations<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishAttendanceLow(AttendanceLowEvent payload) {
        EventEnvelope<AttendanceLowEvent> event = EventEnvelope.of("ATTENDANCE_LOW", payload);
        ProducerRecord<String, Object> record = new ProducerRecord<>(
                TopicConstants.ATTENDANCE_LOW,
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
