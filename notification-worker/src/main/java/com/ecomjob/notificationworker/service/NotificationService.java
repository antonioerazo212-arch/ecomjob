package com.ecomjob.notificationworker.service;

import com.ecomjob.notificationworker.model.NotificationRequest;

public interface NotificationService {

    void send(NotificationRequest request);
}
