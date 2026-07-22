package com.khanhd1nh.payment.domain.port.out;

import com.khanhd1nh.payment.domain.model.Payment;

/**
 * Payment Gateway SPI (Port) — abstracts external payment providers (MOCK, Stripe, VNPay).
 * Demonstrates the power of Hexagonal Architecture: changing payment processor never touches domain logic.
 */
public interface PaymentGatewayPort {
    String charge(Payment payment);
}
