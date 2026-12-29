package com.sms.user.service;

import com.sms.common.constant.RoleConstants;
import com.sms.common.dto.ApiPageResponse;
import com.sms.user.dto.UpdateProfileRequest;
import com.sms.user.dto.UpdateStatusRequest;
import com.sms.user.dto.UserResponse;
import com.sms.user.entity.UserProfile;
import com.sms.user.entity.UserStatus;
import com.sms.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private UserProfile sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new UserProfile();
        sampleUser.setId(10L);
        sampleUser.setAuthUserId(100L);
        sampleUser.setFullName("Alice Student");
        sampleUser.setEmail("alice@sms.local");
        sampleUser.setPhone("1234567890");
        sampleUser.setRole(RoleConstants.ROLE_STUDENT);
        sampleUser.setStatus(UserStatus.ACTIVE);
    }

    @Test
    void getMyProfile_returnsProfile() {
        when(userRepository.findByAuthUserId(100L)).thenReturn(Optional.of(sampleUser));

        UserResponse res = userService.getMyProfile(100L);
        assertThat(res.id()).isEqualTo(10L);
        assertThat(res.email()).isEqualTo("alice@sms.local");
    }

    @Test
    void updateMyProfile_updatesAllowedFieldsOnly() {
        when(userRepository.findByAuthUserId(100L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(UserProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponse res = userService.updateMyProfile(
                100L,
                new UpdateProfileRequest("Alice Updated", "9999999999", "https://cdn/avatar.png")
        );

        assertThat(res.fullName()).isEqualTo("Alice Updated");
        assertThat(res.phone()).isEqualTo("9999999999");
        assertThat(res.avatarUrl()).isEqualTo("https://cdn/avatar.png");
        assertThat(res.role()).isEqualTo(RoleConstants.ROLE_STUDENT);
        assertThat(res.status()).isEqualTo(UserStatus.ACTIVE);
    }

    @Test
    void getUserById_nonOwnerNonAdmin_throwsAccessDenied() {
        when(userRepository.findById(10L)).thenReturn(Optional.of(sampleUser));

        assertThatThrownBy(() -> userService.getUserById(10L, 999L, false))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void getUserById_ownerOrAdmin_succeeds() {
        when(userRepository.findById(10L)).thenReturn(Optional.of(sampleUser));

        assertThat(userService.getUserById(10L, 100L, false).id()).isEqualTo(10L);
        assertThat(userService.getUserById(10L, 999L, true).id()).isEqualTo(10L);
    }

    @Test
    void listUsers_returnsPaginatedResponse() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<UserProfile> page = new PageImpl<>(List.of(sampleUser), pageable, 1);
        when(userRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        ApiPageResponse<UserResponse> res = userService.listUsers(RoleConstants.ROLE_STUDENT, UserStatus.ACTIVE, "alice", pageable);
        assertThat(res.content()).hasSize(1);
        assertThat(res.totalElements()).isEqualTo(1);
    }

    @Test
    void updateUserStatus_transitionsStatus() {
        when(userRepository.findById(10L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(UserProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponse res = userService.updateUserStatus(10L, new UpdateStatusRequest(UserStatus.SUSPENDED));
        assertThat(res.status()).isEqualTo(UserStatus.SUSPENDED);
    }
}

