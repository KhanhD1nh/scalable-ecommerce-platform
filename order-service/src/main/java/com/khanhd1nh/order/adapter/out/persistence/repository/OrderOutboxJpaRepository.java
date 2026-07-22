package com.khanhd1nh.order.adapter.out.persistence.repository;

import com.khanhd1nh.order.adapter.out.persistence.entity.OrderOutboxJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OrderOutboxJpaRepository extends JpaRepository<OrderOutboxJpaEntity, UUID> {
}
