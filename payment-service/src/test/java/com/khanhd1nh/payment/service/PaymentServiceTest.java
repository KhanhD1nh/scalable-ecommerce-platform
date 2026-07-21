package com.khanhd1nh.payment.service;

import com.khanhd1nh.payment.domain.Payment;
import com.khanhd1nh.payment.dto.ProcessPaymentRequest;
import com.khanhd1nh.payment.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentService(paymentRepository);
    }

    @Test
    void processPayment_Success() {
        UUID orderId = UUID.randomUUID();
        String idempotencyKey = "pay-key-123";
        ProcessPaymentRequest request = new ProcessPaymentRequest(orderId, new BigDecimal("199.99"), idempotencyKey);

        when(paymentRepository.findByIdempotencyKey(idempotencyKey)).thenReturn(Optional.empty());
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        Payment payment = paymentService.processPayment(request);

        assertThat(payment).isNotNull();
        assertThat(payment.getOrderId()).isEqualTo(orderId);
        assertThat(payment.getAmount()).isEqualTo(new BigDecimal("199.99"));
        assertThat(payment.getStatus()).isEqualTo("SUCCEEDED");
    }

    @Test
    void processPayment_DuplicateIdempotencyKey_ReturnsExistingPayment() {
        UUID orderId = UUID.randomUUID();
        String idempotencyKey = "pay-key-123";
        Payment existingPayment = new Payment(UUID.randomUUID(), orderId, new BigDecimal("199.99"), idempotencyKey);

        ProcessPaymentRequest request = new ProcessPaymentRequest(orderId, new BigDecimal("199.99"), idempotencyKey);

        when(paymentRepository.findByIdempotencyKey(idempotencyKey)).thenReturn(Optional.of(existingPayment));

        Payment payment = paymentService.processPayment(request);

        assertThat(payment).isSameAs(existingPayment);
    }
}
