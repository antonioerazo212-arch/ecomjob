package com.ecomjob.notificationworker.model;

import com.ecomjob.notificationworker.NotificationChannel;

public record NotificationSelectorType(
        NotificationType type,
        NotificationChannel channel

) {

}
