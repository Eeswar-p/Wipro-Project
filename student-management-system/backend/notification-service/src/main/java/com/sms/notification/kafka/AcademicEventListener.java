package com.sms.notification.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sms.common.constant.TopicConstants;
import com.sms.common.event.*;
import com.sms.notification.entity.Notification;
import com.sms.notification.entity.NotificationChannel;
import com.sms.notification.entity.NotificationType;
import com.sms.notification.entity.ProcessedEvent;
import com.sms.notification.repository.NotificationRepository;
import com.sms.notification.repository.ProcessedEventRepository;
import com.sms.notification.service.EmailNotificationSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
public class AcademicEventListener {

    private static final Logger log = LoggerFactory.getLogger(AcademicEventListener.class);

    private final NotificationRepository notificationRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final EmailNotificationSender emailSender;
    private final ObjectMapper objectMapper;

    public AcademicEventListener(
            NotificationRepository notificationRepository,
            ProcessedEventRepository processedEventRepository,
            EmailNotificationSender emailSender,
            ObjectMapper objectMapper
    ) {
        this.notificationRepository = notificationRepository;
        this.processedEventRepository = processedEventRepository;
        this.emailSender = emailSender;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = TopicConstants.USER_REGISTERED, groupId = "notification-service")
    @Transactional
    public void onUserRegistered(
            EventEnvelope<?> event,
            @Header(name = "X-Correlation-Id", required = false) String correlationId
    ) {
        handleEvent(event, correlationId, () -> {
            UserRegisteredEvent payload = objectMapper.convertValue(event.payload(), UserRegisteredEvent.class);
            String title = "Welcome to Student Management System";
            String message = "Welcome, " + payload.fullName() + "! Your account (" + payload.email() + ") is now active.";
            saveAndDispatch(event.eventId(), payload.authUserId(), NotificationType.USER_REGISTERED, title, message, payload);
        });
    }

    @KafkaListener(topics = TopicConstants.COURSE_ENROLLED, groupId = "notification-service")
    @Transactional
    public void onCourseEnrolled(
            EventEnvelope<?> event,
            @Header(name = "X-Correlation-Id", required = false) String correlationId
    ) {
        handleEvent(event, correlationId, () -> {
            CourseEnrolledEvent payload = objectMapper.convertValue(event.payload(), CourseEnrolledEvent.class);
            String title = "Course Enrollment Confirmed";
            String message = String.format("You have been enrolled in %s — %s (%s).",
                    payload.courseCode(), payload.courseTitle(), payload.academicTerm());
            saveAndDispatch(event.eventId(), payload.authUserId(), NotificationType.COURSE_ENROLLED, title, message, payload);
        });
    }

    @KafkaListener(topics = TopicConstants.ATTENDANCE_LOW, groupId = "notification-service")
    @Transactional
    public void onAttendanceLow(
            EventEnvelope<?> event,
            @Header(name = "X-Correlation-Id", required = false) String correlationId
    ) {
        handleEvent(event, correlationId, () -> {
            AttendanceLowEvent payload = objectMapper.convertValue(event.payload(), AttendanceLowEvent.class);
            String title = "Low Attendance Warning: " + payload.courseCode();
            String message = String.format("Your attendance in %s is %.2f%% (%d/%d), which is below the %.1f%% threshold.",
                    payload.courseCode(), payload.percentage(), payload.attended(), payload.total(), payload.threshold());
            saveAndDispatch(event.eventId(), payload.authUserId(), NotificationType.ATTENDANCE_LOW, title, message, payload);
        });
    }

    @KafkaListener(topics = TopicConstants.RESULT_PUBLISHED, groupId = "notification-service")
    @Transactional
    public void onResultPublished(
            EventEnvelope<?> event,
            @Header(name = "X-Correlation-Id", required = false) String correlationId
    ) {
        handleEvent(event, correlationId, () -> {
            ResultPublishedEvent payload = objectMapper.convertValue(event.payload(), ResultPublishedEvent.class);
            String title = "Semester " + payload.semester() + " Results Published";
            String message = String.format("Your %s Semester %d results are published. SGPA: %s, CGPA: %s.",
                    payload.academicTerm(), payload.semester(), payload.sgpa(), payload.cgpa());
            saveAndDispatch(event.eventId(), payload.authUserId(), NotificationType.RESULT_PUBLISHED, title, message, payload);
        });
    }

    private void handleEvent(EventEnvelope<?> event, String correlationId, Runnable action) {
        if (event == null || event.eventId() == null || event.payload() == null) {
            return;
        }
        if (correlationId != null && !correlationId.isBlank()) {
            MDC.put("traceId", correlationId);
        }
        try {
            if (processedEventRepository.existsById(event.eventId())) {
                log.debug("Skipping duplicate eventId={}", event.eventId());
                return;
            }
            action.run();
            processedEventRepository.save(new ProcessedEvent(event.eventId(), Instant.now()));
        } finally {
            MDC.remove("traceId");
        }
    }

    private void saveAndDispatch(
            String eventId,
            Long authUserId,
            NotificationType type,
            String title,
            String message,
            Object payload
    ) {
        Notification notification = new Notification();
        notification.setEventId(eventId);
        notification.setAuthUserId(authUserId);
        notification.setChannel(NotificationChannel.IN_APP);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setMetadataJson(toJson(payload));
        notification.setRead(false);
        notificationRepository.save(notification);

        emailSender.send(authUserId, title, message);
    }

    private String toJson(Object payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException ex) {
            return null;
        }
    }
}
