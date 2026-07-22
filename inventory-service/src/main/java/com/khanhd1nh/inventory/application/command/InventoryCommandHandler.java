package com.khanhd1nh.inventory.application.command;

import com.khanhd1nh.inventory.domain.model.InventoryItem;
import com.khanhd1nh.inventory.domain.model.InventoryReservation;
import com.khanhd1nh.inventory.domain.port.out.InventoryPersistencePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class InventoryCommandHandler {

    private final InventoryPersistencePort persistencePort;

    public InventoryCommandHandler(InventoryPersistencePort persistencePort) {
        this.persistencePort = persistencePort;
    }

    /** SET STOCK — create or update stock level */
    public InventoryItem setStock(UUID productId, int quantity) {
        InventoryItem item = persistencePort.findItemByProductId(productId)
                .orElseGet(() -> InventoryItem.createNew(productId, 0));
        item.setStock(quantity); // business rule in domain
        return persistencePort.saveItem(item);
    }

    /** RESERVE STOCK — idempotent Saga step */
    public InventoryReservation reserveStock(UUID orderId, List<ReserveStockCommand.ReservationItemCommand> items) {
        // Idempotency: return existing reservation if already done
        return persistencePort.findReservationByOrderId(orderId)
                .orElseGet(() -> doReserve(orderId, items));
    }

    private InventoryReservation doReserve(UUID orderId,
            List<ReserveStockCommand.ReservationItemCommand> items) {
        // Apply business rules on each item — reserve() throws InsufficientStockException
        List<InventoryReservation.ReservationItem> resItems = items.stream().map(cmd -> {
            InventoryItem inv = persistencePort.findItemByProductId(cmd.productId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Product not found in inventory: " + cmd.productId()));
            inv.reserve(cmd.quantity()); // domain enforces stock check
            persistencePort.saveItem(inv);
            return new InventoryReservation.ReservationItem(UUID.randomUUID(), cmd.productId(), cmd.quantity());
        }).toList();

        InventoryReservation reservation = InventoryReservation.create(orderId, resItems);
        return persistencePort.saveReservation(reservation);
    }

    /** RELEASE STOCK — compensating transaction for Saga rollback */
    public InventoryReservation releaseStock(UUID orderId) {
        InventoryReservation reservation = persistencePort.findReservationByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + orderId));
        if (reservation.getStatus() == com.khanhd1nh.inventory.domain.model.ReservationStatus.RELEASED) {
            return reservation;
        }
        reservation.getItems().forEach(item -> {
            persistencePort.findItemByProductId(item.productId()).ifPresent(inv -> {
                inv.release(item.quantity());
                persistencePort.saveItem(inv);
            });
        });
        reservation.release();
        return persistencePort.saveReservation(reservation);
    }

    /** COMMIT STOCK — finalize Saga after payment success */
    public InventoryReservation commitStock(UUID orderId) {
        InventoryReservation reservation = persistencePort.findReservationByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + orderId));
        if (reservation.getStatus() == com.khanhd1nh.inventory.domain.model.ReservationStatus.COMMITTED) {
            return reservation;
        }
        reservation.getItems().forEach(item -> {
            persistencePort.findItemByProductId(item.productId()).ifPresent(inv -> {
                inv.commit(item.quantity());
                persistencePort.saveItem(inv);
            });
        });
        reservation.commit();
        return persistencePort.saveReservation(reservation);
    }
}
