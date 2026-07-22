package com.khanhd1nh.payment.adapter.in.web;

import com.khanhd1nh.payment.application.query.GetPaymentQueryHandler;
import com.khanhd1nh.payment.domain.model.Payment;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentQueryController {

    private final GetPaymentQueryHandler queryHandler;

    public PaymentQueryController(GetPaymentQueryHandler queryHandler) {
        this.queryHandler = queryHandler;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPaymentById(@PathVariable UUID id) {
        return ResponseEntity.ok(queryHandler.getPaymentById(id));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<Payment> getPaymentByOrderId(@PathVariable UUID orderId) {
        return ResponseEntity.ok(queryHandler.getPaymentByOrderId(orderId));
    }
}
