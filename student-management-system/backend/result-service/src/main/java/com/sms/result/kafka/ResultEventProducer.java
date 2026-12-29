package com.sms.result.kafka;

import com.sms.common.constant.TopicConstants;
import com.sms.common.event.EventEnvelope;
import com.sms.common.event.ResultPublishedEvent;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.MDC;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class ResultEventProducer {

    private final KafkaOperations<String, Object> kafkaTemplate;

    public ResultEventProducer(KafkaOperations<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishResultPublished(ResultPublishedEvent payload) {
        EventEnvelope<ResultPublishedEvent> event = EventEnvelope.of("RESULT_PUBLISHED", payload);
        ProducerRecord<String, Object> record = new ProducerRecord<>(
                TopicConstants.RESULT_PUBLISHED,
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
