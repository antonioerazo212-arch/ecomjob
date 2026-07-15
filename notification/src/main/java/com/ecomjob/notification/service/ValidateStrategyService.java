package com.ecomjob.notification.service;

import com.ecomjob.notification.model.NotificationChannel;
import com.ecomjob.notification.model.NotificationType;
import com.ecomjob.notification.model.NotificationValidatorKey;
import com.ecomjob.notification.service.validator.NotificationValidator;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Log4j2
public class ValidateStrategyService {

    private final Map<NotificationValidatorKey, NotificationValidator> validators;


    public ValidateStrategyService(
            List<NotificationValidator> validatorList
    ) {

        this.validators = validatorList.stream()
                .collect(Collectors.toMap(
                        NotificationValidator::supports,
                        Function.identity()
                ));
        log.info("Registered notification validators: {}", validators.keySet());
    }


    public NotificationValidator get(NotificationType type , NotificationChannel notificationChannel) {

        NotificationValidatorKey key = new NotificationValidatorKey(type, notificationChannel);
        NotificationValidator validator = validators.get(key);

        if (validator == null) {
            throw new IllegalArgumentException(
                    "No validator found for type/channel: " + key + ". Registered validators: " + validators.keySet()
            );
        }

        log.info("Selected notification validator {} for {}", validator.getClass().getSimpleName(), key);
        return validator;
    }
}
