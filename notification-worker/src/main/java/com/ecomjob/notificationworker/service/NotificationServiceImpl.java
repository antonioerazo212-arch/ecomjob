package com.ecomjob.notificationworker.service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.ecomjob.notificationworker.NotificationChannel;
import com.ecomjob.notificationworker.NotificationRequest;
import com.ecomjob.notificationworker.strategy.NotificationSenderStrategy;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final Map<NotificationChannel, NotificationSenderStrategy> strategies;

    public NotificationServiceImpl(List<NotificationSenderStrategy> strategies) {
        this.strategies = new EnumMap<>(NotificationChannel.class);
        for (NotificationSenderStrategy strategy : strategies) {
            this.strategies.put(strategy.supportedChannel(), strategy);
        }
    }

    @Override
    public void send(NotificationRequest request) {
        NotificationSenderStrategy strategy = strategies.get(request.channel());
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported notification channel: " + request.channel());
        }
        strategy.send(request);
    }
}
