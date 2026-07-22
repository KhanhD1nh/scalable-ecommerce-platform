package com.khanhd1nh.order.adapter.out.persistence.repository;

import com.khanhd1nh.order.adapter.out.persistence.entity.OrderJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OrderJpaRepository extends JpaRepository<OrderJpaEntity, UUID> {
    Optional<OrderJpaEntity> findByUserIdAndIdempotencyKey(UUID userId, String idempotencyKey);
    Page<OrderJpaEntity> findByUserId(UUID userId, Pageable pageable);
}
