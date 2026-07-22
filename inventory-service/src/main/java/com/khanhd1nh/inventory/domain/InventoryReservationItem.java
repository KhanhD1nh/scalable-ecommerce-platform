package com.khanhd1nh.inventory.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "inventory_reservation_items", schema = "inventory_service")
public class InventoryReservationItem {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private InventoryReservation reservation;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(nullable = false)
    private int quantity;

    public InventoryReservationItem() {
    }

    public InventoryReservationItem(UUID id, InventoryReservation reservation, UUID productId, int quantity) {
        this.id = id;
        this.reservation = reservation;
        this.productId = productId;
        this.quantity = quantity;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public InventoryReservation getReservation() {
        return reservation;
    }

    public void setReservation(InventoryReservation reservation) {
        this.reservation = reservation;
    }

    public UUID getProductId() {
        return productId;
    }

    public void setProductId(UUID productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
