package com.sms.notification.repository;

import com.sms.notification.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findByAuthUserIdOrderByCreatedAtDesc(Long authUserId, Pageable pageable);

    Page<Notification> findByAuthUserIdAndReadFalseOrderByCreatedAtDesc(Long authUserId, Pageable pageable);

    long countByAuthUserIdAndReadFalse(Long authUserId);

    @Modifying
    @Query("UPDATE Notification n SET n.read = true, n.readAt = :now WHERE n.authUserId = :authUserId AND n.read = false")
    int markAllAsRead(@Param("authUserId") Long authUserId, @Param("now") Instant now);
}

