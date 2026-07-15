package com.ecomjob.notificationworker.model;

import com.ecomjob.notificationworker.NotificationChannel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record NotificationRequest(
        @NotNull
        NotificationChannel channel,

        @NotBlank
        String recipient,

        @NotNull
        NotificationType notificationType,

        Map<String, Object> data
) {
}
