package com.ecomjob.notificationworker.strategy;

import com.ecomjob.notificationworker.model.NotificationRequest;
import com.ecomjob.notificationworker.model.NotificationSelectorType;
import java.util.List;

public interface NotificationSenderStrategy {

    List<NotificationSelectorType> supportedTypes();

    void send(NotificationRequest request);
}
