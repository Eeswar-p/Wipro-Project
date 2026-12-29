package com.sms.student.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sms.common.constant.RoleConstants;
import com.sms.common.constant.TopicConstants;
import com.sms.common.event.EventEnvelope;
import com.sms.common.event.UserRegisteredEvent;
import com.sms.student.entity.AcademicStatus;
import com.sms.student.entity.ProcessedEvent;
import com.sms.student.entity.Student;
import com.sms.student.repository.ProcessedEventRepository;
import com.sms.student.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.Year;

@Component
public class StudentEventListener {

    private static final Logger log = LoggerFactory.getLogger(StudentEventListener.class);

    private final StudentRepository studentRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final ObjectMapper objectMapper;

    public StudentEventListener(
            StudentRepository studentRepository,
            ProcessedEventRepository processedEventRepository,
            ObjectMapper objectMapper
    ) {
        this.studentRepository = studentRepository;
        this.processedEventRepository = processedEventRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = TopicConstants.USER_REGISTERED, groupId = "student-service")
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
            if (!RoleConstants.ROLE_STUDENT.equals(payload.role())) {
                processedEventRepository.save(new ProcessedEvent(event.eventId(), Instant.now()));
                return;
            }
            if (studentRepository.existsByAuthUserId(payload.authUserId())) {
                processedEventRepository.save(new ProcessedEvent(event.eventId(), Instant.now()));
                return;
            }

            Student student = new Student();
            student.setAuthUserId(payload.authUserId());
            student.setFullName(payload.fullName());
            student.setEmail(payload.email());
            student.setDepartmentId(payload.departmentId());
            student.setBatchYear(payload.batchYear());
            student.setCurrentSemester(1);
            student.setAcademicStatus(AcademicStatus.ACTIVE);
            student.setRollNumber(generateRollNumber(payload.batchYear(), payload.departmentId(), payload.authUserId()));
            studentRepository.save(student);

            processedEventRepository.save(new ProcessedEvent(event.eventId(), Instant.now()));
            log.info("Provisioned student record for authUserId={} rollNumber={}", payload.authUserId(), student.getRollNumber());
        } finally {
            MDC.remove("traceId");
        }
    }

    public static String generateRollNumber(Integer batchYear, Long departmentId, Long authUserId) {
        int year = batchYear != null ? batchYear : Year.now().getValue();
        long dept = departmentId != null ? departmentId : 0L;
        return String.format("SMS%d-D%d-%05d", year, dept, authUserId);
    }
}

