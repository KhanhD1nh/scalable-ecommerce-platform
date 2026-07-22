package com.khanhd1nh.order.domain.port.out;

import com.khanhd1nh.order.domain.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) — defines what the application needs from persistence.
 * No Spring Data / JPA imports — purely domain concern.
 */
public interface OrderPersistencePort {
    Optional<Order> findById(UUID orderId);
    Optional<Order> findByUserIdAndIdempotencyKey(UUID userId, String idempotencyKey);
    Page<Order> findByUserId(UUID userId, Pageable pageable);
    Order save(Order order);
    void saveOutboxEvent(UUID orderId, String eventType, String payloadJson);
}
