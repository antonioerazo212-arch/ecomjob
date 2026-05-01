package com.ecomjob.notification.dto;

import com.ecomjob.notification.model.NotificationChannel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NotificationRequest(
        @NotNull NotificationChannel channel,
        @NotBlank String recipient,
        @NotBlank String subject,
        @NotBlank String message
) {
}
