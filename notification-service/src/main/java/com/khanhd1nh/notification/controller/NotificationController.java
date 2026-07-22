package com.khanhd1nh.notification.controller;

import com.khanhd1nh.notification.domain.NotificationLog;
import com.khanhd1nh.notification.dto.SendNotificationRequest;
import com.khanhd1nh.notification.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/send")
    public ResponseEntity<NotificationLog> sendNotification(@Valid @RequestBody SendNotificationRequest request) {
        NotificationLog log = notificationService.sendNotification(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(log);
    }

    @GetMapping
    public ResponseEntity<Page<NotificationLog>> getUserNotifications(
            @RequestHeader("X-User-Id") UUID userId,
            Pageable pageable) {
        return ResponseEntity.ok(notificationService.getUserNotifications(userId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationLog> getNotificationById(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(notificationService.getNotificationById(id));
    }
}
