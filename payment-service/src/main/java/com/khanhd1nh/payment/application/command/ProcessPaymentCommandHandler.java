package com.khanhd1nh.payment.application.command;

import com.khanhd1nh.payment.domain.model.Payment;
import com.khanhd1nh.payment.domain.port.out.PaymentGatewayPort;
import com.khanhd1nh.payment.domain.port.out.PaymentPersistencePort;
import com.khanhd1nh.payment.dto.ProcessPaymentRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProcessPaymentCommandHandler {

    private final PaymentPersistencePort persistencePort;
    private final PaymentGatewayPort gatewayPort;

    public ProcessPaymentCommandHandler(PaymentPersistencePort persistencePort,
                                        PaymentGatewayPort gatewayPort) {
        this.persistencePort = persistencePort;
        this.gatewayPort = gatewayPort;
    }

    public Payment processPayment(ProcessPaymentRequest request) {
        // Idempotency check
        var existing = persistencePort.findByIdempotencyKey(request.getIdempotencyKey());
        if (existing.isPresent()) {
            return existing.get();
        }

        Payment payment = Payment.create(
                request.getOrderId(),
                request.getAmount(),
                request.getCurrency(),
                request.getProvider(),
                request.getIdempotencyKey()
        );

        try {
            String txId = gatewayPort.charge(payment);
            payment.markSucceeded(txId);
        } catch (Exception e) {
            payment.markFailed(e.getMessage());
        }

        return persistencePort.save(payment);
    }
}
