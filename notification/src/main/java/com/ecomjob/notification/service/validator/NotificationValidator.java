package com.ecomjob.notification.service.validator;

import com.ecomjob.notification.dto.NotificationRequest;
import com.ecomjob.notification.model.NotificationType;
import com.ecomjob.notification.model.NotificationValidatorKey;

public interface NotificationValidator {
    NotificationValidatorKey supports();
    void validate(NotificationRequest request);
}
