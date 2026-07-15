package com.ecomjob.notification.service;

import com.ecomjob.notification.dto.NotificationRequest;
import com.ecomjob.notification.dto.NotificationResponse;
import com.ecomjob.notification.model.NotificationChannel;
import com.ecomjob.notification.model.NotificationType;
import com.ecomjob.notification.service.impl.NotificationServiceImpl;
import com.ecomjob.notification.service.validator.NotificationValidator;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class NotificationServiceImplTest {

    private final KafkaTemplate<String, NotificationRequest> kafkaTemplate = mock(KafkaTemplate.class);
    private final ValidateStrategyService validateStrategyService = mock(ValidateStrategyService.class);
    private final NotificationValidator validator = mock(NotificationValidator.class);
    private final NotificationService notificationService = new NotificationServiceImpl(
            kafkaTemplate,
            validateStrategyService,
            "notification.send"
    );

    @Test
    void shouldValidateAndQueueAccountVerificationEmail() {
        NotificationRequest request = new NotificationRequest(
                NotificationChannel.EMAIL,
                "user@example.com",
                NotificationType.ACCOUNT_VERIFICATION,
                Map.of(
                        "username", "Antonio",
                        "verificationUrl", "https://ecomjob.test/verify"
                )
        );
        when(validateStrategyService.get(NotificationType.ACCOUNT_VERIFICATION, NotificationChannel.EMAIL))
                .thenReturn(validator);
        when(kafkaTemplate.send("notification.send", "user@example.com", request))
                .thenReturn(new CompletableFuture<SendResult<String, NotificationRequest>>());

        NotificationResponse response = notificationService.send(request);

        verify(validateStrategyService).get(NotificationType.ACCOUNT_VERIFICATION, NotificationChannel.EMAIL);
        verify(validator).validate(request);
        verify(kafkaTemplate).send("notification.send", "user@example.com", request);
        assertEquals(NotificationChannel.EMAIL, response.channel());
        assertEquals("user@example.com", response.recipient());
        assertEquals("QUEUED", response.status());
    }

    @Test
    void shouldValidateAndQueuePasswordResetEmail() {
        NotificationRequest request = new NotificationRequest(
                NotificationChannel.EMAIL,
                "reset@example.com",
                NotificationType.PASSWORD_RESET,
                Map.of(
                        "username", "Antonio",
                        "resetUrl", "https://ecomjob.test/reset"
                )
        );
        when(validateStrategyService.get(NotificationType.PASSWORD_RESET, NotificationChannel.EMAIL))
                .thenReturn(validator);
        when(kafkaTemplate.send("notification.send", "reset@example.com", request))
                .thenReturn(new CompletableFuture<SendResult<String, NotificationRequest>>());

        NotificationResponse response = notificationService.send(request);

        verify(validateStrategyService).get(NotificationType.PASSWORD_RESET, NotificationChannel.EMAIL);
        verify(validator).validate(request);
        verify(kafkaTemplate).send("notification.send", "reset@example.com", request);
        assertEquals(NotificationChannel.EMAIL, response.channel());
        assertEquals("reset@example.com", response.recipient());
        assertEquals("QUEUED", response.status());
    }
}
