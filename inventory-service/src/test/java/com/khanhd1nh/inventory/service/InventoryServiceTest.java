package com.khanhd1nh.inventory.service;

import com.khanhd1nh.inventory.domain.InventoryItem;
import com.khanhd1nh.inventory.domain.InventoryReservation;
import com.khanhd1nh.inventory.dto.ReservationItemDto;
import com.khanhd1nh.inventory.dto.ReserveStockRequest;
import com.khanhd1nh.inventory.dto.SetStockRequest;
import com.khanhd1nh.inventory.repository.InventoryItemRepository;
import com.khanhd1nh.inventory.repository.InventoryReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryItemRepository inventoryItemRepository;

    @Mock
    private InventoryReservationRepository reservationRepository;

    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        inventoryService = new InventoryService(inventoryItemRepository, reservationRepository);
    }

    @Test
    void setStock_Success() {
        UUID productId = UUID.randomUUID();
        SetStockRequest request = new SetStockRequest(productId, 100);

        when(inventoryItemRepository.findById(productId)).thenReturn(Optional.empty());
        when(inventoryItemRepository.save(any(InventoryItem.class))).thenAnswer(inv -> inv.getArgument(0));

        InventoryItem item = inventoryService.setStock(request);

        assertThat(item).isNotNull();
        assertThat(item.getProductId()).isEqualTo(productId);
        assertThat(item.getAvailableQuantity()).isEqualTo(100);
    }

    @Test
    void reserveStock_Success() {
        UUID productId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        InventoryItem item = new InventoryItem(productId, 50);

        ReserveStockRequest request = new ReserveStockRequest(orderId, List.of(new ReservationItemDto(productId, 5)));

        when(reservationRepository.findByOrderId(orderId)).thenReturn(Optional.empty());
        when(inventoryItemRepository.findById(productId)).thenReturn(Optional.of(item));
        when(reservationRepository.save(any(InventoryReservation.class))).thenAnswer(inv -> inv.getArgument(0));

        InventoryReservation reservation = inventoryService.reserveStock(request);

        assertThat(reservation).isNotNull();
        assertThat(reservation.getOrderId()).isEqualTo(orderId);
        assertThat(item.getAvailableQuantity()).isEqualTo(45);
        assertThat(item.getReservedQuantity()).isEqualTo(5);
    }

    @Test
    void reserveStock_InsufficientStock_ThrowsException() {
        UUID productId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        InventoryItem item = new InventoryItem(productId, 2);

        ReserveStockRequest request = new ReserveStockRequest(orderId, List.of(new ReservationItemDto(productId, 5)));

        when(reservationRepository.findByOrderId(orderId)).thenReturn(Optional.empty());
        when(inventoryItemRepository.findById(productId)).thenReturn(Optional.of(item));

        assertThatThrownBy(() -> inventoryService.reserveStock(request))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Insufficient stock");
    }
}
