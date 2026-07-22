package com.khanhd1nh.payment.adapter.out.gateway;

import com.khanhd1nh.payment.domain.model.Payment;
import com.khanhd1nh.payment.domain.port.out.PaymentGatewayPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class MockPaymentGatewayAdapter implements PaymentGatewayPort {

    @Override
    public String charge(Payment payment) {
        // Simulated mock payment gateway charge response
        return "mock-tx-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
