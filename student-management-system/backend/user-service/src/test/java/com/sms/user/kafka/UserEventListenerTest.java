package com.sms.user.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sms.common.constant.RoleConstants;
import com.sms.common.event.EventEnvelope;
import com.sms.common.event.UserRegisteredEvent;
import com.sms.user.entity.ProcessedEvent;
import com.sms.user.entity.UserProfile;
import com.sms.user.repository.ProcessedEventRepository;
import com.sms.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserEventListenerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProcessedEventRepository processedEventRepository;

    private UserEventListener listener;

    @BeforeEach
    void setUp() {
        listener = new UserEventListener(userRepository, processedEventRepository, new ObjectMapper());
    }

    @Test
    void onUserRegistered_newEvent_createsUserAndRecordsEventId() {
        UserRegisteredEvent payload = new UserRegisteredEvent(
                100L, "alice@sms.local", "Alice Student", "1234567890", RoleConstants.ROLE_STUDENT, 1L, 2026
        );
        EventEnvelope<UserRegisteredEvent> envelope = new EventEnvelope<>(
                "evt-1", "USER_REGISTERED", Instant.now(), payload
        );

        when(processedEventRepository.existsById("evt-1")).thenReturn(false);
        when(userRepository.existsByAuthUserId(100L)).thenReturn(false);

        listener.onUserRegistered(envelope, "corr-1");

        verify(userRepository).save(any(UserProfile.class));
        verify(processedEventRepository).save(any(ProcessedEvent.class));
    }

    @Test
    void onUserRegistered_duplicateEventId_skipsWithoutWriting() {
        UserRegisteredEvent payload = new UserRegisteredEvent(
                100L, "alice@sms.local", "Alice Student", null, RoleConstants.ROLE_STUDENT, null, null
        );
        EventEnvelope<UserRegisteredEvent> envelope = new EventEnvelope<>(
                "evt-dup", "USER_REGISTERED", Instant.now(), payload
        );

        when(processedEventRepository.existsById("evt-dup")).thenReturn(true);

        listener.onUserRegistered(envelope, "corr-2");

        verify(userRepository, never()).save(any());
        verify(processedEventRepository, never()).save(any());
    }
}

