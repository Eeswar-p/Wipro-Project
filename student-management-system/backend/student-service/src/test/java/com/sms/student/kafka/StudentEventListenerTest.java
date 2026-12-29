package com.sms.student.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sms.common.constant.RoleConstants;
import com.sms.common.event.EventEnvelope;
import com.sms.common.event.UserRegisteredEvent;
import com.sms.student.entity.ProcessedEvent;
import com.sms.student.entity.Student;
import com.sms.student.repository.ProcessedEventRepository;
import com.sms.student.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentEventListenerTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private ProcessedEventRepository processedEventRepository;

    private StudentEventListener listener;

    @BeforeEach
    void setUp() {
        listener = new StudentEventListener(studentRepository, processedEventRepository, new ObjectMapper());
    }

    @Test
    void onUserRegistered_studentRole_createsStudentAndRecordsEvent() {
        UserRegisteredEvent payload = new UserRegisteredEvent(
                50L, "alice@sms.local", "Alice Student", "123", RoleConstants.ROLE_STUDENT, 1L, 2026
        );
        EventEnvelope<UserRegisteredEvent> event = new EventEnvelope<>("evt-1", "USER_REGISTERED", Instant.now(), payload);

        when(processedEventRepository.existsById("evt-1")).thenReturn(false);
        when(studentRepository.existsByAuthUserId(50L)).thenReturn(false);

        listener.onUserRegistered(event, "corr-1");

        verify(studentRepository).save(any(Student.class));
        verify(processedEventRepository).save(any(ProcessedEvent.class));
    }

    @Test
    void onUserRegistered_facultyOrAdminRole_skipsCreatingStudent() {
        UserRegisteredEvent payload = new UserRegisteredEvent(
                51L, "prof@sms.local", "Prof Bob", null, RoleConstants.ROLE_FACULTY, 1L, null
        );
        EventEnvelope<UserRegisteredEvent> event = new EventEnvelope<>("evt-2", "USER_REGISTERED", Instant.now(), payload);

        when(processedEventRepository.existsById("evt-2")).thenReturn(false);

        listener.onUserRegistered(event, "corr-2");

        verify(studentRepository, never()).save(any());
        verify(processedEventRepository).save(any(ProcessedEvent.class));
    }

    @Test
    void onUserRegistered_duplicateEventId_skipsCompletely() {
        UserRegisteredEvent payload = new UserRegisteredEvent(
                50L, "alice@sms.local", "Alice Student", null, RoleConstants.ROLE_STUDENT, 1L, 2026
        );
        EventEnvelope<UserRegisteredEvent> event = new EventEnvelope<>("evt-dup", "USER_REGISTERED", Instant.now(), payload);

        when(processedEventRepository.existsById("evt-dup")).thenReturn(true);

        listener.onUserRegistered(event, "corr-3");

        verify(studentRepository, never()).save(any());
        verify(processedEventRepository, never()).save(any());
    }
}

