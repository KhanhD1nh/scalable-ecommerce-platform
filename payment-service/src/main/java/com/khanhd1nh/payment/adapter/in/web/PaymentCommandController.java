package com.khanhd1nh.payment.adapter.in.web;

import com.khanhd1nh.payment.application.command.ProcessPaymentCommandHandler;
import com.khanhd1nh.payment.domain.model.Payment;
import com.khanhd1nh.payment.dto.ProcessPaymentRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentCommandController {

    private final ProcessPaymentCommandHandler commandHandler;

    public PaymentCommandController(ProcessPaymentCommandHandler commandHandler) {
        this.commandHandler = commandHandler;
    }

    @PostMapping("/process")
    public ResponseEntity<Payment> processPayment(@Valid @RequestBody ProcessPaymentRequest request) {
        return ResponseEntity.ok(commandHandler.processPayment(request));
    }
}
