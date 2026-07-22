package com.khanhd1nh.order.application.query;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Read model — optimized for query response, not tied to the write model.
 */
public record OrderView(
        UUID orderId,
        UUID userId,
        String status,
        BigDecimal totalAmount,
        String currency,
        List<OrderItemView> items,
        Instant createdAt,
        Instant updatedAt
) {
    public record OrderItemView(
            UUID itemId,
            UUID productId,
            String productNameSnapshot,
            BigDecimal unitPrice,
            int quantity,
            BigDecimal lineTotal
    ) {}
}
