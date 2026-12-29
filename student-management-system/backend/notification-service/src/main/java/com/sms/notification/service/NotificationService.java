package com.sms.notification.service;

import com.sms.common.dto.ApiPageResponse;
import com.sms.common.exception.ResourceNotFoundException;
import com.sms.notification.dto.NotificationResponse;
import com.sms.notification.entity.Notification;
import com.sms.notification.repository.NotificationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional(readOnly = true)
    public ApiPageResponse<NotificationResponse> getMyNotifications(Long authUserId, boolean unreadOnly, Pageable pageable) {
        Page<Notification> page = unreadOnly
                ? notificationRepository.findByAuthUserIdAndReadFalseOrderByCreatedAtDesc(authUserId, pageable)
                : notificationRepository.findByAuthUserIdOrderByCreatedAtDesc(authUserId, pageable);
        List<NotificationResponse> content = page.getContent().stream().map(NotificationResponse::from).toList();
        return new ApiPageResponse<>(content, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages(), page.isLast());
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long authUserId) {
        return notificationRepository.countByAuthUserIdAndReadFalse(authUserId);
    }

    @Transactional
    public NotificationResponse markAsRead(Long id, Long callerAuthUserId) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + id));
        if (!notification.getAuthUserId().equals(callerAuthUserId)) {
            throw new AccessDeniedException("You do not have permission to update this notification");
        }
        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setReadAt(Instant.now());
            notification = notificationRepository.save(notification);
        }
        return NotificationResponse.from(notification);
    }

    @Transactional
    public int markAllAsRead(Long authUserId) {
        return notificationRepository.markAllAsRead(authUserId, Instant.now());
    }
}

