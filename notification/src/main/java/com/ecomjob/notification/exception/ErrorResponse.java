package com.ecomjob.notification.exception;

public record ErrorResponse(
        String error,
        String message
) {
}
