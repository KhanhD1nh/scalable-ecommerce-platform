package com.khanhd1nh.payment.application.query;

import com.khanhd1nh.payment.domain.model.Payment;
import com.khanhd1nh.payment.domain.port.out.PaymentPersistencePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class GetPaymentQueryHandler {

    private final PaymentPersistencePort persistencePort;

    public GetPaymentQueryHandler(PaymentPersistencePort persistencePort) {
        this.persistencePort = persistencePort;
    }

    public Payment getPaymentById(UUID id) {
        return persistencePort.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + id));
    }

    public Payment getPaymentByOrderId(UUID orderId) {
        return persistencePort.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found for order: " + orderId));
    }
}
