package com.sms.notification.service;

import com.sms.common.dto.ApiPageResponse;
import com.sms.notification.dto.NotificationResponse;
import com.sms.notification.entity.Notification;
import com.sms.notification.entity.NotificationType;
import com.sms.notification.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    private Notification sample;

    @BeforeEach
    void setUp() {
        sample = new Notification();
        sample.setId(10L);
        sample.setEventId("evt-1");
        sample.setAuthUserId(50L);
        sample.setType(NotificationType.COURSE_ENROLLED);
        sample.setTitle("Enrolled");
        sample.setMessage("Enrolled in CS101");
        sample.setRead(false);
    }

    @Test
    void getMyNotifications_supportsUnreadOnlyFilter() {
        Pageable pageable = PageRequest.of(0, 20);
        when(notificationRepository.findByAuthUserIdOrderByCreatedAtDesc(50L, pageable))
                .thenReturn(new PageImpl<>(List.of(sample), pageable, 1));
        when(notificationRepository.findByAuthUserIdAndReadFalseOrderByCreatedAtDesc(50L, pageable))
                .thenReturn(new PageImpl<>(List.of(sample), pageable, 1));

        ApiPageResponse<NotificationResponse> all = notificationService.getMyNotifications(50L, false, pageable);
        ApiPageResponse<NotificationResponse> unread = notificationService.getMyNotifications(50L, true, pageable);

        assertThat(all.content()).hasSize(1);
        assertThat(unread.content()).hasSize(1);
    }

    @Test
    void getUnreadCount_returnsCount() {
        when(notificationRepository.countByAuthUserIdAndReadFalse(50L)).thenReturn(3L);
        assertThat(notificationService.getUnreadCount(50L)).isEqualTo(3L);
    }

    @Test
    void markAsRead_ownerSucceedsAndNonOwnerThrowsAccessDenied() {
        when(notificationRepository.findById(10L)).thenReturn(Optional.of(sample));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThatThrownBy(() -> notificationService.markAsRead(10L, 999L))
                .isInstanceOf(AccessDeniedException.class);

        NotificationResponse res = notificationService.markAsRead(10L, 50L);
        assertThat(res.read()).isTrue();
        assertThat(res.readAt()).isNotNull();
    }

    @Test
    void markAllAsRead_returnsUpdatedCount() {
        when(notificationRepository.markAllAsRead(eq(50L), any())).thenReturn(4);
        assertThat(notificationService.markAllAsRead(50L)).isEqualTo(4);
    }
}

