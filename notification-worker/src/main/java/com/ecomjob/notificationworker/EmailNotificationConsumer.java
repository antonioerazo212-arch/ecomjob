package com.ecomjob.notificationworker;

import com.ecomjob.notificationworker.model.NotificationRequest;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.ecomjob.notificationworker.service.NotificationService;

@Component
public class EmailNotificationConsumer {

    private final NotificationService notificationService;

    public EmailNotificationConsumer(
            NotificationService notificationService
    ) {
        this.notificationService = notificationService;
    }

    @KafkaListener(
            topics = "${app.kafka.topics.notification}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(NotificationRequest request) {
        notificationService.send(request);
    }
}
