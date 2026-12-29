package com.sms.common.event;

import java.time.Instant;
import java.util.UUID;

public record EventEnvelope<T>(
        String eventId,
        String eventType,
        Instant occurredAt,
        T payload
) {
    public static <T> EventEnvelope<T> of(String eventType, T payload) {
        return new EventEnvelope<>(
                UUID.randomUUID().toString(),
                eventType,
                Instant.now(),
                payload
        );
    }

    public static <T> EventEnvelope<T> of(String eventType, String sourceService, String correlationId, T payload) {
        return of(eventType, payload);
    }
}
