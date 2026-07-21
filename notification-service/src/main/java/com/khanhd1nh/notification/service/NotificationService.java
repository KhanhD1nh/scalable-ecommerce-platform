package com.khanhd1nh.notification.service;

import com.khanhd1nh.notification.domain.NotificationLog;
import com.khanhd1nh.notification.dto.SendNotificationRequest;
import com.khanhd1nh.notification.repository.NotificationLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class NotificationService {

    private final NotificationLogRepository notificationLogRepository;

    public NotificationService(NotificationLogRepository notificationLogRepository) {
        this.notificationLogRepository = notificationLogRepository;
    }

    @Transactional
    public NotificationLog sendNotification(SendNotificationRequest request) {
        NotificationLog log = new NotificationLog(
                UUID.randomUUID(),
                request.getUserId(),
                request.getOrderId(),
                request.getTemplate()
        );
        if (request.getChannel() != null) {
            log.setChannel(request.getChannel());
        }
        log.setStatus("SENT");

        return notificationLogRepository.save(log);
    }

    public Page<NotificationLog> getUserNotifications(UUID userId, Pageable pageable) {
        return notificationLogRepository.findByUserId(userId, pageable);
    }

    public NotificationLog getNotificationById(UUID id) {
        return notificationLogRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Notification log not found: " + id));
    }
}
