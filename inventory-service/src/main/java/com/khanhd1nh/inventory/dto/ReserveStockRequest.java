package com.khanhd1nh.inventory.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public class ReserveStockRequest {

    @NotNull(message = "Order ID is required")
    private UUID orderId;

    @NotEmpty(message = "Items list cannot be empty")
    @Valid
    private List<ReservationItemDto> items;

    public ReserveStockRequest() {
    }

    public ReserveStockRequest(UUID orderId, List<ReservationItemDto> items) {
        this.orderId = orderId;
        this.items = items;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }

    public List<ReservationItemDto> getItems() {
        return items;
    }

    public void setItems(List<ReservationItemDto> items) {
        this.items = items;
    }
}
