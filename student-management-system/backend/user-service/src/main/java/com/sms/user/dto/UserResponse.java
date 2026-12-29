package com.sms.user.dto;

import com.sms.user.entity.UserProfile;
import com.sms.user.entity.UserStatus;

import java.time.Instant;

public record UserResponse(
        Long id,
        Long authUserId,
        String fullName,
        String email,
        String phone,
        String role,
        String avatarUrl,
        UserStatus status,
        Instant createdAt,
        Instant updatedAt
) {
    public static UserResponse from(UserProfile user) {
        return new UserResponse(
                user.getId(),
                user.getAuthUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.getAvatarUrl(),
                user.getStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}

