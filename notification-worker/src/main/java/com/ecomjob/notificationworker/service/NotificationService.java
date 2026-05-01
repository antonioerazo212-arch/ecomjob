package com.ecomjob.notificationworker.service;

import com.ecomjob.notificationworker.NotificationRequest;

public interface NotificationService {

    void send(NotificationRequest request);
}
