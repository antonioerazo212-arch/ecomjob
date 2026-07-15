package com.ecomjob.notificationworker.controller;

import com.ecomjob.notificationworker.service.DlqReprocessResult;
import com.ecomjob.notificationworker.service.DlqReprocessService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notification-worker/dlq")
public class DlqReprocessController {

    private final DlqReprocessService dlqReprocessService;

    public DlqReprocessController(DlqReprocessService dlqReprocessService) {
        this.dlqReprocessService = dlqReprocessService;
    }

    @PostMapping("/reprocess")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<DlqReprocessResult> reprocess(@RequestBody(required = false) DlqReprocessRequest request) {
        int batchSize = request == null || request.batchSize() == null ? 0 : request.batchSize();
        Long pollTimeoutMs = request == null ? null : request.pollTimeoutMs();

        return ResponseEntity.ok(dlqReprocessService.reprocess(batchSize, pollTimeoutMs));
    }
}
