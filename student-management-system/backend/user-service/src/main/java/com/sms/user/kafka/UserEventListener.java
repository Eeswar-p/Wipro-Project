package com.sms.user.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sms.common.event.EventEnvelope;
import com.sms.common.event.UserRegisteredEvent;
import com.sms.user.entity.ProcessedEvent;
import com.sms.user.entity.UserProfile;
import com.sms.user.entity.UserStatus;
import com.sms.user.repository.ProcessedEventRepository;
import com.sms.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
public class UserEventListener {

    private static final Logger log = LoggerFactory.getLogger(UserEventListener.class);

    private final UserRepository userRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final ObjectMapper objectMapper;

    public UserEventListener(
            UserRepository userRepository,
            ProcessedEventRepository processedEventRepository,
            ObjectMapper objectMapper
    ) {
        this.userRepository = userRepository;
        this.processedEventRepository = processedEventRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "user.registered", groupId = "user-service")
    @Transactional
    public void onUserRegistered(
            EventEnvelope<?> event,
            @Header(name = "X-Correlation-Id", required = false) String correlationId
    ) {
        if (event == null || event.eventId() == null || event.payload() == null) {
            return;
        }
        if (correlationId != null && !correlationId.isBlank()) {
            MDC.put("traceId", correlationId);
        }
        try {
            if (processedEventRepository.existsById(event.eventId())) {
                log.debug("Skipping already processed eventId={}", event.eventId());
                return;
            }
            UserRegisteredEvent payload = objectMapper.convertValue(event.payload(), UserRegisteredEvent.class);
            if (userRepository.existsByAuthUserId(payload.authUserId())) {
                log.debug("User already exists for authUserId={}, recording eventId={}", payload.authUserId(), event.eventId());
                processedEventRepository.save(new ProcessedEvent(event.eventId(), Instant.now()));
                return;
            }

            UserProfile profile = new UserProfile();
            profile.setAuthUserId(payload.authUserId());
            profile.setEmail(payload.email());
            profile.setFullName(payload.fullName());
            profile.setPhone(payload.phone());
            profile.setRole(payload.role());
            profile.setStatus(UserStatus.ACTIVE);
            userRepository.save(profile);

            processedEventRepository.save(new ProcessedEvent(event.eventId(), Instant.now()));
            log.info("Provisioned user profile for authUserId={} from eventId={}", payload.authUserId(), event.eventId());
        } finally {
            MDC.remove("traceId");
        }
    }
}

