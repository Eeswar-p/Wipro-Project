package com.sms.notification.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class LoggingEmailNotificationSender implements EmailNotificationSender {

    private static final Logger log = LoggerFactory.getLogger(LoggingEmailNotificationSender.class);

    @Value("${sms.notifications.email.enabled:false}")
    private boolean emailEnabled;

    @Override
    public void send(Long authUserId, String subject, String body) {
        if (!emailEnabled) {
            log.debug("Email dispatch disabled; skipping email to authUserId={} subject={}", authUserId, subject);
            return;
        }
        log.info("[EMAIL STUB] To authUserId={} | Subject={} | Body={}", authUserId, subject, body);
    }
}

