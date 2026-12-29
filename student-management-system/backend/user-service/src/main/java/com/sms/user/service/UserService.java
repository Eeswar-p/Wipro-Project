package com.sms.user.service;

import com.sms.common.constant.RoleConstants;
import com.sms.common.dto.ApiPageResponse;
import com.sms.common.exception.ResourceNotFoundException;
import com.sms.user.dto.UpdateProfileRequest;
import com.sms.user.dto.UpdateStatusRequest;
import com.sms.user.dto.UserResponse;
import com.sms.user.entity.UserProfile;
import com.sms.user.entity.UserStatus;
import com.sms.user.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserResponse getMyProfile(Long authUserId) {
        UserProfile user = userRepository.findByAuthUserId(authUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found"));
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse updateMyProfile(Long authUserId, UpdateProfileRequest request) {
        UserProfile user = userRepository.findByAuthUserId(authUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found"));
        user.setFullName(request.fullName().trim());
        user.setPhone(request.phone());
        user.setAvatarUrl(request.avatarUrl());
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public ApiPageResponse<UserResponse> listUsers(String role, UserStatus status, String q, Pageable pageable) {
        Specification<UserProfile> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (role != null && !role.isBlank()) {
                predicates.add(cb.equal(root.get("role"), role.trim()));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (q != null && !q.isBlank()) {
                String pattern = "%" + q.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("fullName")), pattern),
                        cb.like(cb.lower(root.get("email")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<UserProfile> page = userRepository.findAll(spec, pageable);
        List<UserResponse> content = page.getContent().stream().map(UserResponse::from).toList();
        return new ApiPageResponse<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id, Long callerAuthUserId, boolean isAdmin) {
        UserProfile user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        if (!isAdmin && !user.getAuthUserId().equals(callerAuthUserId)) {
            throw new AccessDeniedException("You do not have permission to view this user");
        }
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse updateUserStatus(Long id, UpdateStatusRequest request) {
        UserProfile user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        user.setStatus(request.status());
        return UserResponse.from(userRepository.save(user));
    }

    public static boolean isAdminRole(org.springframework.security.core.Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> RoleConstants.ROLE_ADMIN.equals(a.getAuthority()));
    }
}

