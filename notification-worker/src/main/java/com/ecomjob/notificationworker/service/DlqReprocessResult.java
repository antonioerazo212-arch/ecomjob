package com.ecomjob.notificationworker.service;

public record DlqReprocessResult(
        String dlqTopic,
        String targetTopic,
        int requestedBatchSize,
        int read,
        int republished
) {
}
