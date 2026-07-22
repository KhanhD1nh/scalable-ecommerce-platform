package com.khanhd1nh.inventory.domain.port.out;

import com.khanhd1nh.inventory.domain.model.InventoryItem;
import com.khanhd1nh.inventory.domain.model.InventoryReservation;

import java.util.Optional;
import java.util.UUID;

public interface InventoryPersistencePort {
    Optional<InventoryItem> findItemByProductId(UUID productId);
    InventoryItem saveItem(InventoryItem item);
    Optional<InventoryReservation> findReservationByOrderId(UUID orderId);
    InventoryReservation saveReservation(InventoryReservation reservation);
}
