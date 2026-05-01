package com.ecomjob.notification.dto;

import com.ecomjob.notification.model.NotificationChannel;

public record NotificationResponse(
        NotificationChannel channel,
        String recipient,
        String status,
        String detail
) {
}
