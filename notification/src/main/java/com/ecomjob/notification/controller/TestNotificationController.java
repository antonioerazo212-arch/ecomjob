package com.ecomjob.notification.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/notification")
public class TestNotificationController {

    @GetMapping("/test")
    @PreAuthorize("hasAuthority('SCOPE_notification:read')")
    public ResponseEntity<Map<String, String>> test(Principal principal) {
        return ResponseEntity.ok(Map.of(
                "message", "notification-service secure ok",
                "user", principal.getName()
        ));
    }
}
