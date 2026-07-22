package com.khanhd1nh.inventory.application.command;

import java.util.List;
import java.util.UUID;

public record ReserveStockCommand(
        UUID orderId,
        List<ReservationItemCommand> items
) {
    public record ReservationItemCommand(UUID productId, int quantity) {}
}
