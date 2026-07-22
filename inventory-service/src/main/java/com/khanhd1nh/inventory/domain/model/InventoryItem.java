package com.khanhd1nh.inventory.domain.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Pure domain object — no JPA annotations.
 * Business rule (insufficient stock) is enforced here.
 */
public class InventoryItem {

    private final UUID productId;
    private int availableQuantity;
    private int reservedQuantity;
    private final Long version; // for optimistic locking — passed through by adapter
    private Instant updatedAt;

    public InventoryItem(UUID productId, int availableQuantity, int reservedQuantity, Long version) {
        this.productId = productId;
        this.availableQuantity = availableQuantity;
        this.reservedQuantity = reservedQuantity;
        this.version = version;
        this.updatedAt = Instant.now();
    }

    public static InventoryItem createNew(UUID productId, int quantity) {
        return new InventoryItem(productId, quantity, 0, null);
    }

    // ── Business Rules ─────────────────────────────────────────────────────────

    public void setStock(int quantity) {
        if (quantity < 0) throw new IllegalArgumentException("Stock cannot be negative");
        this.availableQuantity = quantity;
        this.updatedAt = Instant.now();
    }

    public void reserve(int quantity) {
        if (this.availableQuantity < quantity) {
            throw new InsufficientStockException(productId, availableQuantity, quantity);
        }
        this.availableQuantity -= quantity;
        this.reservedQuantity += quantity;
        this.updatedAt = Instant.now();
    }

    public void release(int quantity) {
        this.reservedQuantity = Math.max(0, this.reservedQuantity - quantity);
        this.availableQuantity += quantity;
        this.updatedAt = Instant.now();
    }

    public void commit(int quantity) {
        this.reservedQuantity = Math.max(0, this.reservedQuantity - quantity);
        this.updatedAt = Instant.now();
    }

    // ── Getters ────────────────────────────────────────────────────────────────
    public UUID getProductId() { return productId; }
    public int getAvailableQuantity() { return availableQuantity; }
    public int getReservedQuantity() { return reservedQuantity; }
    public Long getVersion() { return version; }
    public Instant getUpdatedAt() { return updatedAt; }
}
