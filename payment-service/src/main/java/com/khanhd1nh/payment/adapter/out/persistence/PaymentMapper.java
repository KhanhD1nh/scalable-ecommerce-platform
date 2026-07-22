package com.khanhd1nh.payment.adapter.out.persistence;

import com.khanhd1nh.payment.adapter.out.persistence.entity.PaymentJpaEntity;
import com.khanhd1nh.payment.domain.model.Payment;
import com.khanhd1nh.payment.domain.model.PaymentStatus;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public Payment toDomain(PaymentJpaEntity entity) {
        return Payment.reconstitute(
                entity.getId(),
                entity.getOrderId(),
                PaymentStatus.valueOf(entity.getStatus()),
                entity.getAmount(),
                entity.getCurrency(),
                entity.getProvider(),
                entity.getProviderTransactionId(),
                entity.getIdempotencyKey(),
                entity.getFailureReason(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public PaymentJpaEntity toEntity(Payment domain) {
        PaymentJpaEntity entity = new PaymentJpaEntity();
        entity.setId(domain.getId());
        entity.setOrderId(domain.getOrderId());
        entity.setStatus(domain.getStatus().name());
        entity.setAmount(domain.getAmount());
        entity.setCurrency(domain.getCurrency());
        entity.setProvider(domain.getProvider());
        entity.setProviderTransactionId(domain.getProviderTransactionId());
        entity.setIdempotencyKey(domain.getIdempotencyKey());
        entity.setFailureReason(domain.getFailureReason());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        return entity;
    }
}
