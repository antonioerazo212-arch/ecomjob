package com.ecomjob.notificationworker.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.ecomjob.notificationworker.model.NotificationSelectorType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import com.ecomjob.notificationworker.NotificationChannel;
import com.ecomjob.notificationworker.model.NotificationRequest;
import com.ecomjob.notificationworker.strategy.NotificationSenderStrategy;

@Service
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final Map<NotificationSelectorType, NotificationSenderStrategy> strategies;

    public NotificationServiceImpl(List<NotificationSenderStrategy> strategies) {
        this.strategies = strategies.stream()
                .flatMap(strategy -> strategy.supportedTypes().stream()
                        .map(selector -> Map.entry(selector, strategy)))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }


    @Override
    public void send(NotificationRequest request) {

        NotificationSelectorType key =   new NotificationSelectorType(request.notificationType(), request.channel());
        NotificationSenderStrategy strategy = strategies.get(key);

        if (strategy == null) {
            throw new IllegalArgumentException(
                    "Unsupported notification type/channel: " + request.notificationType() + "/" + request.channel()
            );
        }
        log.info("Selected notification validator {} for {}", strategy.getClass().getSimpleName(), key);
        strategy.send(request);
    }
}
