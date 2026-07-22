package com.khanhd1nh.order.domain.port.in.command;

import java.util.List;
import java.util.UUID;

public record CreateOrderCommand(
        UUID userId,
        String idempotencyKey,
        List<OrderItemCommand> items
) {
    public record OrderItemCommand(
            UUID productId,
            String productNameSnapshot,
            java.math.BigDecimal unitPrice,
            int quantity
    ) {}
}
