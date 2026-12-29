package com.sms.auth.service;

import com.sms.auth.dto.AuthResponse;
import com.sms.auth.dto.LoginRequest;
import com.sms.auth.dto.RegisterRequest;
import com.sms.auth.dto.RegisterResponse;
import com.sms.auth.entity.AuthUser;
import com.sms.auth.entity.RefreshToken;
import com.sms.auth.repository.AuthUserRepository;
import com.sms.auth.repository.RefreshTokenRepository;
import com.sms.common.constant.RoleConstants;
import com.sms.common.event.EventEnvelope;
import com.sms.common.event.UserRegisteredEvent;
import com.sms.common.exception.BusinessRuleException;
import com.sms.common.exception.ConflictException;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Set;

@Service
public class AuthService {

    public static final String TOPIC_USER_REGISTERED = "user.registered";
    private static final String ISSUER = "sms-auth-service";
    private static final Set<String> ALLOWED_ADMIN_CREATED_ROLES = Set.of(
            RoleConstants.ROLE_STUDENT,
            RoleConstants.ROLE_FACULTY,
            RoleConstants.ROLE_ADMIN
    );

    private final AuthUserRepository authUserRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final KafkaOperations<String, Object> kafkaTemplate;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${jwt.access-token-ttl-seconds:900}")
    private long accessTokenTtlSeconds = 900;

    @Value("${jwt.refresh-token-ttl-days:7}")
    private long refreshTokenTtlDays = 7;

    public AuthService(
            AuthUserRepository authUserRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder,
            KafkaOperations<String, Object> kafkaTemplate
    ) {
        this.authUserRepository = authUserRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.kafkaTemplate = kafkaTemplate;
    }

    public record AuthTokenResult(AuthResponse response, String rawRefreshToken) {
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request, Authentication callerAuth) {
        String targetRole = resolveTargetRole(request.role(), callerAuth);
        String normalizedEmail = normalizeEmail(request.email());

        if (authUserRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("Email is already registered");
        }

        AuthUser user = new AuthUser();
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(targetRole);
        user.setEnabled(true);

        AuthUser saved = authUserRepository.save(user);

        UserRegisteredEvent payload = new UserRegisteredEvent(
                saved.getId(),
                saved.getEmail(),
                request.fullName(),
                request.phone(),
                saved.getRole(),
                request.departmentId(),
                request.batchYear()
        );
        EventEnvelope<UserRegisteredEvent> envelope = EventEnvelope.of("USER_REGISTERED", payload);
        publishAfterCommit(TOPIC_USER_REGISTERED, String.valueOf(saved.getId()), envelope);

        return new RegisterResponse(saved.getId(), saved.getEmail(), saved.getRole());
    }

    @Transactional
    public AuthTokenResult login(LoginRequest request) {
        String normalizedEmail = normalizeEmail(request.email());
        AuthUser user = authUserRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new BusinessRuleException("Invalid email or password", HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessRuleException("Invalid email or password", HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS");
        }
        if (!user.isEnabled()) {
            throw new BusinessRuleException("Account is disabled", HttpStatus.FORBIDDEN, "ACCOUNT_DISABLED");
        }

        String accessToken = issueAccessToken(user);
        String rawRefreshToken = issueAndStoreRefreshToken(user);

        AuthResponse response = new AuthResponse(
                accessToken,
                "Bearer",
                accessTokenTtlSeconds,
                user.getId(),
                user.getEmail(),
                user.getRole()
        );
        return new AuthTokenResult(response, rawRefreshToken);
    }

    @Transactional
    public AuthTokenResult refresh(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new BusinessRuleException("Refresh token is missing", HttpStatus.UNAUTHORIZED, "INVALID_REFRESH_TOKEN");
        }
        String tokenHash = sha256Hex(rawRefreshToken);
        RefreshToken existing = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new BusinessRuleException("Invalid refresh token", HttpStatus.UNAUTHORIZED, "INVALID_REFRESH_TOKEN"));

        if (existing.isRevoked() || existing.getExpiresAt().isBefore(Instant.now())) {
            throw new BusinessRuleException("Refresh token is expired or revoked", HttpStatus.UNAUTHORIZED, "INVALID_REFRESH_TOKEN");
        }

        AuthUser user = existing.getUser();
        if (!user.isEnabled()) {
            throw new BusinessRuleException("Account is disabled", HttpStatus.FORBIDDEN, "ACCOUNT_DISABLED");
        }

        existing.setRevoked(true);
        refreshTokenRepository.save(existing);

        String newAccessToken = issueAccessToken(user);
        String newRawRefreshToken = issueAndStoreRefreshToken(user);

        AuthResponse response = new AuthResponse(
                newAccessToken,
                "Bearer",
                accessTokenTtlSeconds,
                user.getId(),
                user.getEmail(),
                user.getRole()
        );
        return new AuthTokenResult(response, newRawRefreshToken);
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }
        String tokenHash = sha256Hex(rawRefreshToken);
        refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(token -> {
            if (!token.isRevoked()) {
                token.setRevoked(true);
                refreshTokenRepository.save(token);
            }
        });
    }

    private String resolveTargetRole(String requestedRole, Authentication callerAuth) {
        if (requestedRole == null || requestedRole.isBlank() || RoleConstants.ROLE_STUDENT.equals(requestedRole)) {
            return RoleConstants.ROLE_STUDENT;
        }
        if (!ALLOWED_ADMIN_CREATED_ROLES.contains(requestedRole)) {
            throw new BusinessRuleException("Invalid role: " + requestedRole, HttpStatus.BAD_REQUEST, "INVALID_ROLE");
        }
        boolean isAdmin = callerAuth != null
                && callerAuth.isAuthenticated()
                && callerAuth.getAuthorities().stream()
                .anyMatch(auth -> RoleConstants.ROLE_ADMIN.equals(auth.getAuthority()));
        if (!isAdmin) {
            throw new AccessDeniedException("Only ADMIN can register non-student accounts");
        }
        return requestedRole;
    }

    private String issueAccessToken(AuthUser user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .subject(String.valueOf(user.getId()))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(accessTokenTtlSeconds))
                .claim("email", user.getEmail())
                .claim("role", user.getRole())
                .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    private String issueAndStoreRefreshToken(AuthUser user) {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);

        RefreshToken entity = new RefreshToken();
        entity.setUser(user);
        entity.setTokenHash(sha256Hex(rawToken));
        entity.setExpiresAt(Instant.now().plus(refreshTokenTtlDays, ChronoUnit.DAYS));
        entity.setRevoked(false);
        refreshTokenRepository.save(entity);

        return rawToken;
    }

    private void publishAfterCommit(String topic, String key, Object payload) {
        String traceId = MDC.get("traceId");
        Runnable publishTask = () -> {
            ProducerRecord<String, Object> record = new ProducerRecord<>(topic, key, payload);
            if (traceId != null && !traceId.isBlank()) {
                record.headers().add("X-Correlation-Id", traceId.getBytes(StandardCharsets.UTF_8));
            }
            kafkaTemplate.send(record);
        };

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    publishTask.run();
                }
            });
        } else {
            publishTask.run();
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public static String sha256Hex(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }
}

