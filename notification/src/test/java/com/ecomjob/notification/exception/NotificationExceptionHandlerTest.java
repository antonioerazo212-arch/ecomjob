package com.ecomjob.notification.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

class NotificationExceptionHandlerTest {

    private final NotificationExceptionHandler handler = new NotificationExceptionHandler();

    @Test
    void shouldReturnBadRequestBodyForNotificationValidationException() {
        ResponseEntity<ErrorResponse> response = handler.handleNotificationValidation(
                new NotificationValidationException("data is required")
        );

        assertEquals(400, response.getStatusCode().value());
        assertEquals("NOTIFICATION_VALIDATION_ERROR", response.getBody().error());
        assertEquals("data is required", response.getBody().message());
    }
}
