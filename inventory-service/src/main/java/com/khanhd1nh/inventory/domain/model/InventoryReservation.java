package com.khanhd1nh.inventory.domain.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * InventoryReservation aggregate — pure Java, no JPA.
 */
public class InventoryReservation {

    private final UUID id;
    private final UUID orderId;
    private ReservationStatus status;
    private final List<ReservationItem> items;
    private final Instant createdAt;
    private Instant updatedAt;

    private InventoryReservation(UUID id, UUID orderId, ReservationStatus status,
                                  List<ReservationItem> items, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.orderId = orderId;
        this.status = status;
        this.items = new ArrayList<>(items);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static InventoryReservation create(UUID orderId, List<ReservationItem> items) {
        return new InventoryReservation(UUID.randomUUID(), orderId, ReservationStatus.RESERVED,
                items, Instant.now(), Instant.now());
    }

    public static InventoryReservation reconstitute(UUID id, UUID orderId, ReservationStatus status,
                                                     List<ReservationItem> items,
                                                     Instant createdAt, Instant updatedAt) {
        return new InventoryReservation(id, orderId, status, items, createdAt, updatedAt);
    }

    public void release() {
        if (this.status == ReservationStatus.RELEASED) return;
        this.status = ReservationStatus.RELEASED;
        this.updatedAt = Instant.now();
    }

    public void commit() {
        if (this.status == ReservationStatus.COMMITTED) return;
        this.status = ReservationStatus.COMMITTED;
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getOrderId() { return orderId; }
    public ReservationStatus getStatus() { return status; }
    public List<ReservationItem> getItems() { return List.copyOf(items); }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public record ReservationItem(UUID id, UUID productId, int quantity) {}
}
