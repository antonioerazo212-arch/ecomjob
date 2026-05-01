package com.ecomjob.notification.service.impl;

import com.ecomjob.notification.dto.NotificationRequest;
import com.ecomjob.notification.dto.NotificationResponse;
import com.ecomjob.notification.service.NotificationService;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final KafkaTemplate<String, NotificationRequest> kafkaTemplate;
    private final String notificationTopic;

    public NotificationServiceImpl(
            KafkaTemplate<String, NotificationRequest> kafkaTemplate,
            @org.springframework.beans.factory.annotation.Value("${app.kafka.topics.notification}") String notificationTopic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.notificationTopic = notificationTopic;
    }

    @Override
    public NotificationResponse send(NotificationRequest request) {
        kafkaTemplate.send(notificationTopic, request.recipient(), request);
        return new NotificationResponse(
                request.channel(),
                request.recipient(),
                "QUEUED",
                "Notification request published successfully"
        );
    }
}
