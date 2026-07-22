package com.khanhd1nh.payment.domain.port.out;

import com.khanhd1nh.payment.domain.model.Payment;
import java.util.Optional;
import java.util.UUID;

public interface PaymentPersistencePort {
    Optional<Payment> findById(UUID id);
    Optional<Payment> findByOrderId(UUID orderId);
    Optional<Payment> findByIdempotencyKey(String idempotencyKey);
    Payment save(Payment payment);
}
