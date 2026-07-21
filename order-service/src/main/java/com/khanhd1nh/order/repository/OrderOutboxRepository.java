package com.khanhd1nh.order.repository;

import com.khanhd1nh.order.domain.OrderOutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface OrderOutboxRepository extends JpaRepository<OrderOutboxEvent, UUID> {
    List<OrderOutboxEvent> findByStatus(String status);
}
