package com.sms.notification.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sms.common.constant.RoleConstants;
import com.sms.common.event.*;
import com.sms.notification.entity.Notification;
import com.sms.notification.entity.NotificationType;
import com.sms.notification.entity.ProcessedEvent;
import com.sms.notification.repository.NotificationRepository;
import com.sms.notification.repository.ProcessedEventRepository;
import com.sms.notification.service.EmailNotificationSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AcademicEventListenerTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private ProcessedEventRepository processedEventRepository;

    @Mock
    private EmailNotificationSender emailSender;

    private AcademicEventListener listener;

    @BeforeEach
    void setUp() {
        listener = new AcademicEventListener(notificationRepository, processedEventRepository, emailSender, new ObjectMapper());
    }

    @Test
    void onUserRegistered_createsNotificationAndRecordsEvent() {
        var payload = new UserRegisteredEvent(50L, "alice@sms.local", "Alice", null, RoleConstants.ROLE_STUDENT, 1L, 2026);
        var event = new EventEnvelope<>("evt-1", "USER_REGISTERED", Instant.now(), payload);
        when(processedEventRepository.existsById("evt-1")).thenReturn(false);

        listener.onUserRegistered(event, "corr-1");

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        assertThat(captor.getValue().getType()).isEqualTo(NotificationType.USER_REGISTERED);
        assertThat(captor.getValue().getAuthUserId()).isEqualTo(50L);
        verify(processedEventRepository).save(any(ProcessedEvent.class));
    }

    @Test
    void onCourseEnrolled_createsNotification() {
        var payload = new CourseEnrolledEvent(1L, 5L, 50L, 100L, "CS101", "Intro to CS", "2026-FALL");
        var event = new EventEnvelope<>("evt-2", "COURSE_ENROLLED", Instant.now(), payload);
        when(processedEventRepository.existsById("evt-2")).thenReturn(false);

        listener.onCourseEnrolled(event, "corr-2");

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        assertThat(captor.getValue().getType()).isEqualTo(NotificationType.COURSE_ENROLLED);
        assertThat(captor.getValue().getMessage()).contains("CS101");
    }

    @Test
    void onAttendanceLow_createsNotification() {
        var payload = new AttendanceLowEvent(5L, 50L, 100L, "CS101", "Intro to CS", 6, 10, 60.0, 75.0);
        var event = new EventEnvelope<>("evt-3", "ATTENDANCE_LOW", Instant.now(), payload);
        when(processedEventRepository.existsById("evt-3")).thenReturn(false);

        listener.onAttendanceLow(event, "corr-3");

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        assertThat(captor.getValue().getType()).isEqualTo(NotificationType.ATTENDANCE_LOW);
        assertThat(captor.getValue().getMessage()).contains("60.00%");
    }

    @Test
    void onResultPublished_createsNotification() {
        var payload = new ResultPublishedEvent(5L, 50L, "2026-FALL", 1, new BigDecimal("9.00"), new BigDecimal("9.00"), 4);
        var event = new EventEnvelope<>("evt-4", "RESULT_PUBLISHED", Instant.now(), payload);
        when(processedEventRepository.existsById("evt-4")).thenReturn(false);

        listener.onResultPublished(event, "corr-4");

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        assertThat(captor.getValue().getType()).isEqualTo(NotificationType.RESULT_PUBLISHED);
        assertThat(captor.getValue().getMessage()).contains("9.00");
    }

    @Test
    void duplicateEventId_skipsWithoutWriting() {
        var payload = new UserRegisteredEvent(50L, "alice@sms.local", "Alice", null, RoleConstants.ROLE_STUDENT, 1L, 2026);
        var event = new EventEnvelope<>("evt-dup", "USER_REGISTERED", Instant.now(), payload);
        when(processedEventRepository.existsById("evt-dup")).thenReturn(true);

        listener.onUserRegistered(event, "corr-5");

        verify(notificationRepository, never()).save(any());
        verify(processedEventRepository, never()).save(any());
    }
}

