package com.ecomjob.notification.service.validator.impl;

import com.ecomjob.notification.dto.NotificationRequest;
import com.ecomjob.notification.exception.NotificationValidationException;
import com.ecomjob.notification.model.NotificationChannel;
import com.ecomjob.notification.model.NotificationType;
import com.ecomjob.notification.model.NotificationValidatorKey;
import com.ecomjob.notification.service.validator.NotificationValidator;
import org.springframework.stereotype.Component;

@Component
public class EmailResetValidate implements NotificationValidator {
    @Override
    public NotificationValidatorKey supports() {
        return new NotificationValidatorKey(NotificationType.PASSWORD_RESET, NotificationChannel.EMAIL);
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
        if (!request.data().containsKey("resetUrl")) {
            throw new NotificationValidationException(
                    "resetUrl en data is required"
            );
        }
    }
}
