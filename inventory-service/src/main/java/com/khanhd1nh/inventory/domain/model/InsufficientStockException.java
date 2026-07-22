package com.khanhd1nh.inventory.domain.model;

import java.util.UUID;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(UUID productId, int available, int requested) {
        super(String.format("Insufficient stock for product %s. Available: %d, Requested: %d",
                productId, available, requested));
    }
}
