package com.khanhd1nh.payment.adapter.out.persistence.repository;

import com.khanhd1nh.payment.adapter.out.persistence.entity.PaymentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PaymentJpaRepository extends JpaRepository<PaymentJpaEntity, UUID> {
    Optional<PaymentJpaEntity> findByOrderId(UUID orderId);
    Optional<PaymentJpaEntity> findByIdempotencyKey(String idempotencyKey);
}
