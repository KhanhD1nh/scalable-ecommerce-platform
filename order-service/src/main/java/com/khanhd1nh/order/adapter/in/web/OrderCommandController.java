package com.khanhd1nh.order.adapter.in.web;

import com.khanhd1nh.order.application.query.OrderView;
import com.khanhd1nh.order.domain.model.Order;
import com.khanhd1nh.order.domain.port.in.command.CancelOrderUseCase;
import com.khanhd1nh.order.domain.port.in.command.CreateOrderCommand;
import com.khanhd1nh.order.domain.port.in.command.CreateOrderUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Command Controller — handles only write operations (POST, PUT, DELETE).
 * Injects use case ports, NOT service classes.
 * Never returns domain objects — always maps to HTTP response DTOs.
 */
@RestController
@RequestMapping("/api/v1/orders")
public class OrderCommandController {

    private final CreateOrderUseCase createOrderUseCase;
    private final CancelOrderUseCase cancelOrderUseCase;

    public OrderCommandController(CreateOrderUseCase createOrderUseCase,
                                  CancelOrderUseCase cancelOrderUseCase) {
        this.createOrderUseCase = createOrderUseCase;
        this.cancelOrderUseCase = cancelOrderUseCase;
    }

    @PostMapping
    public ResponseEntity<OrderHttpResponse> createOrder(
            @RequestHeader("X-User-Id") UUID userId,
            @Valid @RequestBody CreateOrderHttpRequest request) {

        CreateOrderCommand command = new CreateOrderCommand(
                userId,
                request.idempotencyKey(),
                request.items().stream()
                        .map(i -> new CreateOrderCommand.OrderItemCommand(
                                i.productId(), i.productNameSnapshot(), i.unitPrice(), i.quantity()))
                        .toList());

        Order order = createOrderUseCase.createOrder(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(OrderHttpResponse.from(order));
    }

    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<OrderHttpResponse> cancelOrder(@PathVariable UUID orderId) {
        Order order = cancelOrderUseCase.cancelOrder(orderId);
        return ResponseEntity.ok(OrderHttpResponse.from(order));
    }

    // ── HTTP Request / Response DTOs (inner records) ──────────────────────────

    public record CreateOrderHttpRequest(
            @NotBlank String idempotencyKey,
            @NotEmpty @Valid List<OrderItemHttpRequest> items
    ) {}

    public record OrderItemHttpRequest(
            @NotNull UUID productId,
            @NotBlank String productNameSnapshot,
            @NotNull @Positive BigDecimal unitPrice,
            @Positive int quantity
    ) {}

    public record OrderHttpResponse(
            UUID orderId,
            UUID userId,
            String status,
            BigDecimal totalAmount,
            String currency,
            List<OrderView.OrderItemView> items,
            String createdAt
    ) {
        static OrderHttpResponse from(Order order) {
            var items = order.getItems().stream()
                    .map(i -> new OrderView.OrderItemView(
                            i.getId(), i.getProductId(), i.getProductNameSnapshot(),
                            i.getUnitPrice(), i.getQuantity(), i.getLineTotal()))
                    .toList();
            return new OrderHttpResponse(
                    order.getId(), order.getUserId(), order.getStatus().name(),
                    order.getTotalAmount(), order.getCurrency(), items,
                    order.getCreatedAt().toString());
        }
    }
}
