package com.ecomjob.notificationworker;

public record NotificationRequest(
        NotificationChannel channel,
        String recipient,
        String subject,
        String message
) {
}
