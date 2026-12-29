package com.sms.auth.service;

import com.sms.auth.dto.LoginRequest;
import com.sms.auth.dto.RegisterRequest;
import com.sms.auth.dto.RegisterResponse;
import com.sms.auth.entity.AuthUser;
import com.sms.auth.entity.RefreshToken;
import com.sms.auth.repository.AuthUserRepository;
import com.sms.auth.repository.RefreshTokenRepository;
import com.sms.common.constant.RoleConstants;
import com.sms.common.exception.BusinessRuleException;
import com.sms.common.exception.ConflictException;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthUserRepository authUserRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtEncoder jwtEncoder;

    @Mock
    private KafkaOperations<String, Object> kafkaTemplate;

    @InjectMocks
    private AuthService authService;

    private AuthUser sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new AuthUser();
        sampleUser.setId(1L);
        sampleUser.setEmail("student@sms.local");
        sampleUser.setPasswordHash("hashed-pw");
        sampleUser.setRole(RoleConstants.ROLE_STUDENT);
        sampleUser.setEnabled(true);
    }

    @Test
    void register_studentSuccess_publishesEventAfterCommit() {
        RegisterRequest req = new RegisterRequest(
                "Student@SMS.local ",
                "StrongPass@1",
                "Alice Student",
                "1234567890",
                10L,
                2026,
                null
        );
        when(authUserRepository.existsByEmailIgnoreCase("student@sms.local")).thenReturn(false);
        when(passwordEncoder.encode("StrongPass@1")).thenReturn("hashed-pw");
        when(authUserRepository.save(any(AuthUser.class))).thenReturn(sampleUser);

        TransactionSynchronizationManager.initSynchronization();
        try {
            RegisterResponse res = authService.register(req, null);
            assertThat(res.userId()).isEqualTo(1L);
            assertThat(res.email()).isEqualTo("student@sms.local");
            assertThat(res.role()).isEqualTo(RoleConstants.ROLE_STUDENT);

            verify(kafkaTemplate, never()).send(any(ProducerRecord.class));
            for (TransactionSynchronization sync : TransactionSynchronizationManager.getSynchronizations()) {
                sync.afterCommit();
            }
            verify(kafkaTemplate).send(any(ProducerRecord.class));
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void register_duplicateEmail_throwsConflict() {
        RegisterRequest req = new RegisterRequest(
                "student@sms.local",
                "StrongPass@1",
                "Alice Student",
                null,
                null,
                null,
                null
        );
        when(authUserRepository.existsByEmailIgnoreCase("student@sms.local")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(req, null))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void register_unauthenticatedAdminRole_throwsAccessDenied() {
        RegisterRequest req = new RegisterRequest(
                "admin@sms.local",
                "StrongPass@1",
                "Evil Admin",
                null,
                null,
                null,
                RoleConstants.ROLE_ADMIN
        );

        assertThatThrownBy(() -> authService.register(req, null))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void register_authenticatedAdminCreatesFaculty_succeeds() {
        RegisterRequest req = new RegisterRequest(
                "prof@sms.local",
                "StrongPass@1",
                "Prof Bob",
                null,
                1L,
                null,
                RoleConstants.ROLE_FACULTY
        );
        AuthUser faculty = new AuthUser();
        faculty.setId(2L);
        faculty.setEmail("prof@sms.local");
        faculty.setRole(RoleConstants.ROLE_FACULTY);

        var adminAuth = new UsernamePasswordAuthenticationToken(
                "99",
                null,
                List.of(new SimpleGrantedAuthority(RoleConstants.ROLE_ADMIN))
        );

        when(authUserRepository.existsByEmailIgnoreCase("prof@sms.local")).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("hashed");
        when(authUserRepository.save(any(AuthUser.class))).thenReturn(faculty);

        RegisterResponse res = authService.register(req, adminAuth);
        assertThat(res.role()).isEqualTo(RoleConstants.ROLE_FACULTY);
    }

    @Test
    void login_success_issuesJwtAndRefreshToken() {
        when(authUserRepository.findByEmailIgnoreCase("student@sms.local")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("StrongPass@1", "hashed-pw")).thenReturn(true);
        Jwt mockJwt = Jwt.withTokenValue("jwt-token-123")
                .header("alg", "RS256")
                .claim("sub", "1")
                .build();
        when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(mockJwt);

        AuthService.AuthTokenResult result = authService.login(new LoginRequest("student@sms.local", "StrongPass@1"));

        assertThat(result.response().accessToken()).isEqualTo("jwt-token-123");
        assertThat(result.response().tokenType()).isEqualTo("Bearer");
        assertThat(result.rawRefreshToken()).isNotBlank();
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    void login_badPassword_throwsUnauthorized() {
        when(authUserRepository.findByEmailIgnoreCase("student@sms.local")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("wrong", "hashed-pw")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("student@sms.local", "wrong")))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void login_disabledAccount_throwsForbidden() {
        sampleUser.setEnabled(false);
        when(authUserRepository.findByEmailIgnoreCase("student@sms.local")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("StrongPass@1", "hashed-pw")).thenReturn(true);

        assertThatThrownBy(() -> authService.login(new LoginRequest("student@sms.local", "StrongPass@1")))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void refresh_validToken_rotatesTokenAndIssuesNewAccessToken() {
        String rawToken = "raw-refresh-token";
        RefreshToken stored = new RefreshToken();
        stored.setUser(sampleUser);
        stored.setTokenHash(AuthService.sha256Hex(rawToken));
        stored.setExpiresAt(Instant.now().plus(3, ChronoUnit.DAYS));
        stored.setRevoked(false);

        when(refreshTokenRepository.findByTokenHash(AuthService.sha256Hex(rawToken))).thenReturn(Optional.of(stored));
        Jwt mockJwt = Jwt.withTokenValue("new-jwt-456")
                .header("alg", "RS256")
                .claim("sub", "1")
                .build();
        when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(mockJwt);

        AuthService.AuthTokenResult result = authService.refresh(rawToken);

        assertThat(stored.isRevoked()).isTrue();
        assertThat(result.response().accessToken()).isEqualTo("new-jwt-456");
        assertThat(result.rawRefreshToken()).isNotEqualTo(rawToken);
        verify(refreshTokenRepository, times(2)).save(any(RefreshToken.class));
    }

    @Test
    void refresh_expiredOrRevoked_throwsUnauthorized() {
        String rawToken = "expired-token";
        RefreshToken stored = new RefreshToken();
        stored.setUser(sampleUser);
        stored.setTokenHash(AuthService.sha256Hex(rawToken));
        stored.setExpiresAt(Instant.now().minus(1, ChronoUnit.HOURS));
        stored.setRevoked(false);

        when(refreshTokenRepository.findByTokenHash(AuthService.sha256Hex(rawToken))).thenReturn(Optional.of(stored));

        assertThatThrownBy(() -> authService.refresh(rawToken))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void logout_revokesToken() {
        String rawToken = "logout-token";
        RefreshToken stored = new RefreshToken();
        stored.setUser(sampleUser);
        stored.setTokenHash(AuthService.sha256Hex(rawToken));
        stored.setExpiresAt(Instant.now().plus(1, ChronoUnit.DAYS));
        stored.setRevoked(false);

        when(refreshTokenRepository.findByTokenHash(AuthService.sha256Hex(rawToken))).thenReturn(Optional.of(stored));

        authService.logout(rawToken);

        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(captor.capture());
        assertThat(captor.getValue().isRevoked()).isTrue();
    }
}

