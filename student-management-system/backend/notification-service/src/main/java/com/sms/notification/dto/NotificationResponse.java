package com.sms.notification.dto;

import com.sms.notification.entity.Notification;
import com.sms.notification.entity.NotificationChannel;
import com.sms.notification.entity.NotificationType;
import java.time.Instant;

public record NotificationResponse(
        Long id,
        String eventId,
        Long authUserId,
        NotificationChannel channel,
        NotificationType type,
        String title,
        String message,
        String metadataJson,
        boolean read,
        Instant readAt,
        Instant createdAt
) {
    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(
                n.getId(),
                n.getEventId(),
                n.getAuthUserId(),
                n.getChannel(),
                n.getType(),
                n.getTitle(),
                n.getMessage(),
                n.getMetadataJson(),
                n.isRead(),
                n.getReadAt(),
                n.getCreatedAt()
        );
    }
}

