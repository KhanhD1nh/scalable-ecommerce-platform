package com.khanhd1nh.order.application.command;

import java.util.UUID;

public class DuplicateOrderException extends RuntimeException {
    private final UUID existingOrderId;

    public DuplicateOrderException(UUID existingOrderId) {
        super("Order already exists with id: " + existingOrderId);
        this.existingOrderId = existingOrderId;
    }

    public UUID getExistingOrderId() { return existingOrderId; }
}
