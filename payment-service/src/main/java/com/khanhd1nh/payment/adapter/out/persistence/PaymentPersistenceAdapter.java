package com.khanhd1nh.payment.adapter.out.persistence;

import com.khanhd1nh.payment.adapter.out.persistence.repository.PaymentJpaRepository;
import com.khanhd1nh.payment.domain.model.Payment;
import com.khanhd1nh.payment.domain.port.out.PaymentPersistencePort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class PaymentPersistenceAdapter implements PaymentPersistencePort {

    private final PaymentJpaRepository jpaRepository;
    private final PaymentMapper mapper;

    public PaymentPersistenceAdapter(PaymentJpaRepository jpaRepository, PaymentMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Payment> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Payment> findByOrderId(UUID orderId) {
        return jpaRepository.findByOrderId(orderId).map(mapper::toDomain);
    }

    @Override
    public Optional<Payment> findByIdempotencyKey(String idempotencyKey) {
        return jpaRepository.findByIdempotencyKey(idempotencyKey).map(mapper::toDomain);
    }

    @Override
    public Payment save(Payment payment) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(payment)));
    }
}
