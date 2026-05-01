package com.ecomjob.notification.service;

import com.ecomjob.notification.dto.NotificationRequest;
import com.ecomjob.notification.dto.NotificationResponse;
import com.ecomjob.notification.model.NotificationChannel;
import com.ecomjob.notification.service.impl.NotificationServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class NotificationServiceImplTest {

    private final KafkaTemplate<String, NotificationRequest> kafkaTemplate = mock(KafkaTemplate.class);
    private final NotificationService notificationService = new NotificationServiceImpl(
            kafkaTemplate,
            "notification.send"
    );

    @Test
    void shouldSendEmailNotificationWithEmailStrategy() {
        NotificationRequest request = new NotificationRequest(
                NotificationChannel.EMAIL,
                "user@example.com",
                "Welcome",
                "Hello from Ecomjob"
        );

        NotificationResponse response = notificationService.send(request);

        assertEquals(NotificationChannel.EMAIL, response.channel());
        assertEquals("user@example.com", response.recipient());
        assertEquals("QUEUED", response.status());
    }

    @Test
    void shouldSendWhatsAppNotificationWithWhatsAppStrategy() {
        NotificationRequest request = new NotificationRequest(
                NotificationChannel.WHATSAPP,
                "+5491122334455",
                "Order",
                "Your order has shipped"
        );

        NotificationResponse response = notificationService.send(request);

        assertEquals(NotificationChannel.WHATSAPP, response.channel());
        assertEquals("+5491122334455", response.recipient());
        assertEquals("QUEUED", response.status());
    }
}
