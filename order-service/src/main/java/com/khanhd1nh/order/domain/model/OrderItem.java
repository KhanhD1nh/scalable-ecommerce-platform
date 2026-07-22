package com.khanhd1nh.order.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Pure domain value object — zero framework dependency.
 */
public class OrderItem {

    private final UUID id;
    private final UUID productId;
    private final String productNameSnapshot;
    private final BigDecimal unitPrice;
    private final int quantity;
    private final BigDecimal lineTotal;

    public OrderItem(UUID id, UUID productId, String productNameSnapshot,
                     BigDecimal unitPrice, int quantity) {
        this.id = id;
        this.productId = productId;
        this.productNameSnapshot = productNameSnapshot;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public UUID getId() { return id; }
    public UUID getProductId() { return productId; }
    public String getProductNameSnapshot() { return productNameSnapshot; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public BigDecimal getLineTotal() { return lineTotal; }
}
