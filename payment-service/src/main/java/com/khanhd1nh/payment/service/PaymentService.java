package com.khanhd1nh.payment.service;

import com.khanhd1nh.payment.domain.Payment;
import com.khanhd1nh.payment.dto.ProcessPaymentRequest;
import com.khanhd1nh.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public Payment processPayment(ProcessPaymentRequest request) {
        Optional<Payment> existingPayment = paymentRepository.findByIdempotencyKey(request.getIdempotencyKey());
        if (existingPayment.isPresent()) {
            return existingPayment.get();
        }

        Payment payment = new Payment(
                UUID.randomUUID(),
                request.getOrderId(),
                request.getAmount(),
                request.getIdempotencyKey()
        );
        payment.setCurrency(request.getCurrency());
        payment.setProvider(request.getProvider());
        payment.setStatus("SUCCEEDED");
        payment.setProviderTransactionId("mock-tx-" + UUID.randomUUID().toString().substring(0, 8));

        return paymentRepository.save(payment);
    }

    public Payment getPaymentById(UUID id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + id));
    }

    public Payment getPaymentByOrderId(UUID orderId) {
        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found for order: " + orderId));
    }
}
