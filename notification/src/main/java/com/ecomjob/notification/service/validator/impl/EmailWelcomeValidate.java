package com.ecomjob.notification.service.validator.impl;

import com.ecomjob.notification.dto.NotificationRequest;
import com.ecomjob.notification.exception.NotificationValidationException;
import com.ecomjob.notification.model.NotificationChannel;
import com.ecomjob.notification.model.NotificationType;
import com.ecomjob.notification.model.NotificationValidatorKey;
import com.ecomjob.notification.service.validator.NotificationValidator;
import org.springframework.stereotype.Component;

@Component
public class EmailWelcomeValidate implements NotificationValidator {

    @Override
    public NotificationValidatorKey supports() {
        return new NotificationValidatorKey(NotificationType.WELCOME, NotificationChannel.EMAIL);
    }

    @Override
    public void validate(NotificationRequest request) {
        if (request.data() == null) {
            throw new NotificationValidationException(
                    "data is required"
            );
        }
        if (!request.data().containsKey("username")) {
            throw new NotificationValidationException(
                    "username en data is required"
            );
        }
        if (!request.data().containsKey("loginUrl")) {
            throw new NotificationValidationException(
                    "loginUrl en data is required"
            );
        }
    }
}
