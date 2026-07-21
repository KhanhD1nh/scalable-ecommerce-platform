package com.khanhd1nh.notification.service;

import com.khanhd1nh.notification.domain.NotificationLog;
import com.khanhd1nh.notification.dto.SendNotificationRequest;
import com.khanhd1nh.notification.repository.NotificationLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationLogRepository notificationLogRepository;

    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationService(notificationLogRepository);
    }

    @Test
    void sendNotification_Success() {
        UUID userId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        SendNotificationRequest request = new SendNotificationRequest(userId, orderId, "ORDER_CONFIRMATION");

        when(notificationLogRepository.save(any(NotificationLog.class))).thenAnswer(inv -> inv.getArgument(0));

        NotificationLog log = notificationService.sendNotification(request);

        assertThat(log).isNotNull();
        assertThat(log.getUserId()).isEqualTo(userId);
        assertThat(log.getOrderId()).isEqualTo(orderId);
        assertThat(log.getTemplate()).isEqualTo("ORDER_CONFIRMATION");
        assertThat(log.getStatus()).isEqualTo("SENT");
    }
}
