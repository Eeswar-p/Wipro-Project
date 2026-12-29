package com.sms.faculty.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sms.common.constant.RoleConstants;
import com.sms.common.constant.TopicConstants;
import com.sms.common.event.EventEnvelope;
import com.sms.common.event.UserRegisteredEvent;
import com.sms.faculty.entity.Faculty;
import com.sms.faculty.entity.FacultyStatus;
import com.sms.faculty.entity.ProcessedEvent;
import com.sms.faculty.repository.FacultyRepository;
import com.sms.faculty.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;

@Component
public class FacultyEventListener {

    private static final Logger log = LoggerFactory.getLogger(FacultyEventListener.class);

    private final FacultyRepository facultyRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final ObjectMapper objectMapper;

    public FacultyEventListener(
            FacultyRepository facultyRepository,
            ProcessedEventRepository processedEventRepository,
            ObjectMapper objectMapper
    ) {
        this.facultyRepository = facultyRepository;
        this.processedEventRepository = processedEventRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = TopicConstants.USER_REGISTERED, groupId = "faculty-service")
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
            if (!RoleConstants.ROLE_FACULTY.equals(payload.role())) {
                processedEventRepository.save(new ProcessedEvent(event.eventId(), Instant.now()));
                return;
            }
            if (facultyRepository.existsByAuthUserId(payload.authUserId())) {
                processedEventRepository.save(new ProcessedEvent(event.eventId(), Instant.now()));
                return;
            }

            Faculty faculty = new Faculty();
            faculty.setAuthUserId(payload.authUserId());
            faculty.setEmployeeCode(generateEmployeeCode(payload.authUserId()));
            faculty.setFullName(payload.fullName());
            faculty.setEmail(payload.email());
            faculty.setDepartmentId(payload.departmentId());
            faculty.setJoiningDate(LocalDate.now());
            faculty.setStatus(FacultyStatus.ACTIVE);
            facultyRepository.save(faculty);

            processedEventRepository.save(new ProcessedEvent(event.eventId(), Instant.now()));
            log.info("Provisioned faculty record for authUserId={} employeeCode={}", payload.authUserId(), faculty.getEmployeeCode());
        } finally {
            MDC.remove("traceId");
        }
    }

    public static String generateEmployeeCode(Long authUserId) {
        return String.format("FAC-%05d", authUserId);
    }
}

