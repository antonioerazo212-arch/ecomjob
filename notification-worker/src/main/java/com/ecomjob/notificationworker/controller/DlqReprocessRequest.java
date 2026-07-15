package com.ecomjob.notificationworker.controller;

public record DlqReprocessRequest(
        Integer batchSize,
        Long pollTimeoutMs
) {
}
