package com.ecomjob.notification.service;

import com.ecomjob.notification.dto.NotificationRequest;
import com.ecomjob.notification.dto.NotificationResponse;

public interface NotificationService {

    NotificationResponse send(NotificationRequest request);
}
