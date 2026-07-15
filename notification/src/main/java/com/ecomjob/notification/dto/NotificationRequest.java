package com.ecomjob.notification.dto;

import com.ecomjob.notification.model.NotificationChannel;
import com.ecomjob.notification.model.NotificationType;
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
