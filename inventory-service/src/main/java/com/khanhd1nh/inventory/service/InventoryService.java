package com.khanhd1nh.inventory.service;

import com.khanhd1nh.inventory.domain.InventoryItem;
import com.khanhd1nh.inventory.domain.InventoryReservation;
import com.khanhd1nh.inventory.domain.InventoryReservationItem;
import com.khanhd1nh.inventory.dto.ReservationItemDto;
import com.khanhd1nh.inventory.dto.ReserveStockRequest;
import com.khanhd1nh.inventory.dto.SetStockRequest;
import com.khanhd1nh.inventory.repository.InventoryItemRepository;
import com.khanhd1nh.inventory.repository.InventoryReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class InventoryService {

    private final InventoryItemRepository inventoryItemRepository;
    private final InventoryReservationRepository reservationRepository;

    public InventoryService(InventoryItemRepository inventoryItemRepository, InventoryReservationRepository reservationRepository) {
        this.inventoryItemRepository = inventoryItemRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public InventoryItem setStock(SetStockRequest request) {
        InventoryItem item = inventoryItemRepository.findById(request.getProductId())
                .orElseGet(() -> new InventoryItem(request.getProductId(), 0));

        item.setAvailableQuantity(request.getQuantity());
        return inventoryItemRepository.save(item);
    }

    public InventoryItem getStock(UUID productId) {
        return inventoryItemRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Inventory item not found for product: " + productId));
    }

    @Transactional
    public InventoryReservation reserveStock(ReserveStockRequest request) {
        if (reservationRepository.findByOrderId(request.getOrderId()).isPresent()) {
            return reservationRepository.findByOrderId(request.getOrderId()).get();
        }

        InventoryReservation reservation = new InventoryReservation(UUID.randomUUID(), request.getOrderId());

        for (ReservationItemDto itemDto : request.getItems()) {
            InventoryItem item = inventoryItemRepository.findById(itemDto.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found in inventory: " + itemDto.getProductId()));

            if (item.getAvailableQuantity() < itemDto.getQuantity()) {
                throw new IllegalStateException("Insufficient stock for product: " + itemDto.getProductId() +
                        ". Available: " + item.getAvailableQuantity() + ", Requested: " + itemDto.getQuantity());
            }

            item.setAvailableQuantity(item.getAvailableQuantity() - itemDto.getQuantity());
            item.setReservedQuantity(item.getReservedQuantity() + itemDto.getQuantity());
            inventoryItemRepository.save(item);

            InventoryReservationItem resItem = new InventoryReservationItem(
                    UUID.randomUUID(),
                    reservation,
                    itemDto.getProductId(),
                    itemDto.getQuantity()
            );
            reservation.getItems().add(resItem);
        }

        return reservationRepository.save(reservation);
    }

    @Transactional
    public InventoryReservation releaseStock(UUID orderId) {
        InventoryReservation reservation = reservationRepository.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found for order: " + orderId));

        if ("RELEASED".equals(reservation.getStatus())) {
            return reservation;
        }

        for (InventoryReservationItem item : reservation.getItems()) {
            InventoryItem invItem = inventoryItemRepository.findById(item.getProductId()).orElse(null);
            if (invItem != null) {
                invItem.setReservedQuantity(Math.max(0, invItem.getReservedQuantity() - item.getQuantity()));
                invItem.setAvailableQuantity(invItem.getAvailableQuantity() + item.getQuantity());
                inventoryItemRepository.save(invItem);
            }
        }

        reservation.setStatus("RELEASED");
        return reservationRepository.save(reservation);
    }

    @Transactional
    public InventoryReservation commitStock(UUID orderId) {
        InventoryReservation reservation = reservationRepository.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found for order: " + orderId));

        if ("COMMITTED".equals(reservation.getStatus())) {
            return reservation;
        }

        for (InventoryReservationItem item : reservation.getItems()) {
            InventoryItem invItem = inventoryItemRepository.findById(item.getProductId()).orElse(null);
            if (invItem != null) {
                invItem.setReservedQuantity(Math.max(0, invItem.getReservedQuantity() - item.getQuantity()));
                inventoryItemRepository.save(invItem);
            }
        }

        reservation.setStatus("COMMITTED");
        return reservationRepository.save(reservation);
    }
}
