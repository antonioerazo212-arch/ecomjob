package com.ecomjob.notificationworker.strategy;

import com.ecomjob.notificationworker.model.NotificationSelectorType;
import com.ecomjob.notificationworker.model.NotificationType;
import java.util.List;
import org.springframework.stereotype.Component;

import com.ecomjob.notificationworker.NotificationChannel;
import com.ecomjob.notificationworker.model.NotificationRequest;

@Component
public class WhatsappNotificationSenderStrategy implements NotificationSenderStrategy {

    @Override
    public List<NotificationSelectorType> supportedTypes() {
        return List.of(
                new NotificationSelectorType(NotificationType.ACCOUNT_VERIFICATION, NotificationChannel.WHATSAPP)
        );
    }

    @Override
    public void send(NotificationRequest request) {
        throw new UnsupportedOperationException(
                "WhatsApp notification sending is not implemented yet for recipient: " + request.recipient()
        );
    }
}
