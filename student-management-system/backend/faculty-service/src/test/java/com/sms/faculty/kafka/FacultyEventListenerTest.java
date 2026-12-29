package com.sms.faculty.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sms.common.constant.RoleConstants;
import com.sms.common.event.EventEnvelope;
import com.sms.common.event.UserRegisteredEvent;
import com.sms.faculty.entity.Faculty;
import com.sms.faculty.entity.ProcessedEvent;
import com.sms.faculty.repository.FacultyRepository;
import com.sms.faculty.repository.ProcessedEventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FacultyEventListenerTest {

    @Mock
    private FacultyRepository facultyRepository;

    @Mock
    private ProcessedEventRepository processedEventRepository;

    private FacultyEventListener listener;

    @BeforeEach
    void setUp() {
        listener = new FacultyEventListener(facultyRepository, processedEventRepository, new ObjectMapper());
    }

    @Test
    void onUserRegistered_facultyRole_createsFacultyAndRecordsEvent() {
        UserRegisteredEvent payload = new UserRegisteredEvent(
                30L, "bob@sms.local", "Prof Bob", null, RoleConstants.ROLE_FACULTY, 1L, null
        );
        EventEnvelope<UserRegisteredEvent> event = new EventEnvelope<>("evt-f1", "USER_REGISTERED", Instant.now(), payload);

        when(processedEventRepository.existsById("evt-f1")).thenReturn(false);
        when(facultyRepository.existsByAuthUserId(30L)).thenReturn(false);

        listener.onUserRegistered(event, "corr-f1");

        verify(facultyRepository).save(any(Faculty.class));
        verify(processedEventRepository).save(any(ProcessedEvent.class));
    }

    @Test
    void onUserRegistered_studentRole_skipsFacultyCreation() {
        UserRegisteredEvent payload = new UserRegisteredEvent(
                50L, "alice@sms.local", "Alice Student", null, RoleConstants.ROLE_STUDENT, 1L, 2026
        );
        EventEnvelope<UserRegisteredEvent> event = new EventEnvelope<>("evt-f2", "USER_REGISTERED", Instant.now(), payload);

        when(processedEventRepository.existsById("evt-f2")).thenReturn(false);

        listener.onUserRegistered(event, "corr-f2");

        verify(facultyRepository, never()).save(any());
        verify(processedEventRepository).save(any(ProcessedEvent.class));
    }

    @Test
    void onUserRegistered_duplicateEventId_skipsCompletely() {
        UserRegisteredEvent payload = new UserRegisteredEvent(
                30L, "bob@sms.local", "Prof Bob", null, RoleConstants.ROLE_FACULTY, 1L, null
        );
        EventEnvelope<UserRegisteredEvent> event = new EventEnvelope<>("evt-fdup", "USER_REGISTERED", Instant.now(), payload);

        when(processedEventRepository.existsById("evt-fdup")).thenReturn(true);

        listener.onUserRegistered(event, "corr-f3");

        verify(facultyRepository, never()).save(any());
        verify(processedEventRepository, never()).save(any());
    }
}

