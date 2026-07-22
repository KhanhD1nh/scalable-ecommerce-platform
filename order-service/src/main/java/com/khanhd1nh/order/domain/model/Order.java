package com.khanhd1nh.order.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Order Aggregate Root — pure Java domain object.
 * Zero dependency on any framework (no @Entity, no Spring, no Jackson).
 * Business rules are enforced here, not in the service layer.
 */
public class Order {

    private final UUID id;
    private final UUID userId;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private final String currency;
    private final String idempotencyKey;
    private final List<OrderItem> items;
    private final Instant createdAt;
    private Instant updatedAt;

    // Private constructor — use factory method
    private Order(UUID id, UUID userId, OrderStatus status, BigDecimal totalAmount,
                  String currency, String idempotencyKey, List<OrderItem> items,
                  Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.userId = userId;
        this.status = status;
        this.totalAmount = totalAmount;
        this.currency = currency;
        this.idempotencyKey = idempotencyKey;
        this.items = new ArrayList<>(items);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /** Factory method — creates a new PENDING order with computed total. */
    public static Order create(UUID userId, List<OrderItem> items, String idempotencyKey) {
        BigDecimal total = items.stream()
                .map(OrderItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new Order(
                UUID.randomUUID(),
                userId,
                OrderStatus.PENDING,
                total,
                "USD",
                idempotencyKey,
                items,
                Instant.now(),
                Instant.now()
        );
    }

    /** Reconstitution constructor — used by persistence adapter to rebuild from DB. */
    public static Order reconstitute(UUID id, UUID userId, OrderStatus status,
                                     BigDecimal totalAmount, String currency,
                                     String idempotencyKey, List<OrderItem> items,
                                     Instant createdAt, Instant updatedAt) {
        return new Order(id, userId, status, totalAmount, currency,
                idempotencyKey, items, createdAt, updatedAt);
    }

    // ── Business Rules ────────────────────────────────────────────────────────

    public void cancel() {
        if (this.status == OrderStatus.COMPLETED) {
            throw new IllegalStateException("Cannot cancel a completed order: " + this.id);
        }
        if (this.status == OrderStatus.CANCELLED) {
            return; // idempotent
        }
        this.status = OrderStatus.CANCELLED;
        this.updatedAt = Instant.now();
    }

    public void confirm() {
        if (this.status != OrderStatus.PENDING) {
            throw new IllegalStateException("Order must be PENDING to confirm: " + this.id);
        }
        this.status = OrderStatus.CONFIRMED;
        this.updatedAt = Instant.now();
    }

    public void complete() {
        if (this.status != OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Order must be CONFIRMED to complete: " + this.id);
        }
        this.status = OrderStatus.COMPLETED;
        this.updatedAt = Instant.now();
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public OrderStatus getStatus() { return status; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getCurrency() { return currency; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public List<OrderItem> getItems() { return List.copyOf(items); }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
