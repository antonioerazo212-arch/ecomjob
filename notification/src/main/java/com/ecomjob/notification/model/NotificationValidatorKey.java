package com.ecomjob.notification.model;

public record NotificationValidatorKey(
        NotificationType type,
        NotificationChannel channel
) {}