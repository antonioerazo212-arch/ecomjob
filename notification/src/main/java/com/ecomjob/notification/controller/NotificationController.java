package com.ecomjob.notification.controller;

import com.ecomjob.notification.dto.NotificationRequest;
import com.ecomjob.notification.dto.NotificationResponse;
import com.ecomjob.notification.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/notification")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/test")
    @PreAuthorize("hasAuthority('SCOPE_notification:read')")
    public ResponseEntity<Map<String, String>> test(Principal principal) {
        return ResponseEntity.ok(Map.of(
                "message", "notification-service secure ok",
                "user", principal.getName()
        ));
    }

    @PostMapping("/send")
    @PreAuthorize("hasAuthority('SCOPE_notification:write')")
    public ResponseEntity<NotificationResponse> send(@Valid @RequestBody NotificationRequest request) {
        return ResponseEntity.ok(notificationService.send(request));
    }
}
