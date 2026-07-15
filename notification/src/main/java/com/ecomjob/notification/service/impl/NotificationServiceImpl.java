package com.ecomjob.notification.service.impl;

import com.ecomjob.notification.dto.NotificationRequest;
import com.ecomjob.notification.dto.NotificationResponse;
import com.ecomjob.notification.exception.NotificationValidationException;
import com.ecomjob.notification.service.NotificationService;
import com.ecomjob.notification.service.ValidateStrategyService;
import com.ecomjob.notification.service.validator.NotificationValidator;
import lombok.extern.log4j.Log4j2;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@Log4j2
public class NotificationServiceImpl implements NotificationService {

    private final KafkaTemplate<String, NotificationRequest> kafkaTemplate;
    private final ValidateStrategyService validateStrategyService;
    private final String notificationTopic;

    public NotificationServiceImpl(
            KafkaTemplate<String, NotificationRequest> kafkaTemplate,
            ValidateStrategyService validateStrategyService,
            @org.springframework.beans.factory.annotation.Value("${app.kafka.topics.notification}") String notificationTopic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.validateStrategyService = validateStrategyService;
        this.notificationTopic = notificationTopic;
    }

    @Override
    public NotificationResponse send(NotificationRequest request) {

        log.info("validating notification to topic {} and request channel:{}", notificationTopic, request.channel());



        try {
            NotificationValidator validator = validateStrategyService.get(request.notificationType(), request.channel());
            validator.validate(request);
        } catch (NotificationValidationException exception) {
            log.warn(
                    "Notification validation failed for channel:{} type:{} recipient:{} data:{} reason:{}",
                    request.channel(),
                    request.notificationType(),
                    request.recipient(),
                    request.data(),
                    exception.getMessage()
            );
            throw exception;
        }

        log.info("Notification validated for channel:{} type:{}", request.channel(), request.notificationType());
        log.info("Sending notification to topic {} and request channel:{}", notificationTopic, request.channel());

        try {
            CompletableFuture<SendResult<String, NotificationRequest>> future =
                    kafkaTemplate.send(notificationTopic, request.recipient(), request);

            future.whenComplete((result, exception) -> {
                if (exception != null) {
                    log.error(
                            "Failed to send notification to topic {} channel:{} type:{} recipient:{}",
                            notificationTopic,
                            request.channel(),
                            request.notificationType(),
                            request.recipient(),
                            exception
                    );
                    return;
                }

                log.info(
                        "Sent notification to topic {} partition:{} offset:{} channel:{} type:{}",
                        result.getRecordMetadata().topic(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset(),
                        request.channel(),
                        request.notificationType()
                );
            });
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Failed to queue notification to Kafka topic " + notificationTopic,
                    exception
            );
        }

        return new NotificationResponse(
                request.channel(),
                request.recipient(),
                "QUEUED",
                "Notification request published successfully"
        );
    }
}
