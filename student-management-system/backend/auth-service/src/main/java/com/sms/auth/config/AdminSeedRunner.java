package com.sms.auth.config;

import com.sms.auth.entity.AuthUser;
import com.sms.auth.repository.AuthUserRepository;
import com.sms.common.constant.RoleConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
@ConditionalOnProperty(name = "app.admin-seed.enabled", havingValue = "true")
public class AdminSeedRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeedRunner.class);

    private final AuthUserRepository authUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin-seed.email:}")
    private String adminEmail;

    @Value("${app.admin-seed.password:}")
    private String adminPassword;

    public AdminSeedRunner(AuthUserRepository authUserRepository, PasswordEncoder passwordEncoder) {
        this.authUserRepository = authUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (adminEmail == null || adminEmail.isBlank() || adminPassword == null || adminPassword.isBlank()) {
            log.warn("ADMIN_SEED_ENABLED=true but ADMIN_SEED_EMAIL or ADMIN_SEED_PASSWORD is blank; skipping.");
            return;
        }
        String normalizedEmail = adminEmail.trim().toLowerCase(Locale.ROOT);
        if (authUserRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            log.info("Seed admin already exists: {}", normalizedEmail);
            return;
        }
        AuthUser admin = new AuthUser();
        admin.setEmail(normalizedEmail);
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setRole(RoleConstants.ROLE_ADMIN);
        admin.setEnabled(true);
        authUserRepository.save(admin);
        log.info("Seeded initial admin user: {}", normalizedEmail);
    }
}

