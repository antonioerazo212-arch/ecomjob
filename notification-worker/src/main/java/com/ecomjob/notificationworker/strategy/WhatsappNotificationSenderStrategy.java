package com.ecomjob.notificationworker.strategy;

import org.springframework.stereotype.Component;

import com.ecomjob.notificationworker.NotificationChannel;
import com.ecomjob.notificationworker.NotificationRequest;

@Component
public class WhatsappNotificationSenderStrategy implements NotificationSenderStrategy {

    @Override
    public NotificationChannel supportedChannel() {
        return NotificationChannel.WHATSAPP;
    }

    @Override
    public void send(NotificationRequest request) {
        throw new UnsupportedOperationException(
                "WhatsApp notification sending is not implemented yet for recipient: " + request.recipient()
        );
    }
}
