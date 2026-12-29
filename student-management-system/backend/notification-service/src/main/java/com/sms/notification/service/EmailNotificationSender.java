package com.sms.notification.service;

public interface EmailNotificationSender {

    void send(Long authUserId, String subject, String body);
}

