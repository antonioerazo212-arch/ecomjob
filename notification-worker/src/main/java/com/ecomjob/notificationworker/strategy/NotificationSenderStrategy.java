package com.ecomjob.notificationworker.strategy;

import com.ecomjob.notificationworker.NotificationChannel;
import com.ecomjob.notificationworker.NotificationRequest;

public interface NotificationSenderStrategy {

    NotificationChannel supportedChannel();

    void send(NotificationRequest request);
}
