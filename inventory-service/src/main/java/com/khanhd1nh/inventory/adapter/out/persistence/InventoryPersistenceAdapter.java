package com.khanhd1nh.inventory.adapter.out.persistence;

import com.khanhd1nh.inventory.adapter.out.persistence.entity.InventoryItemJpaEntity;
import com.khanhd1nh.inventory.adapter.out.persistence.entity.InventoryReservationJpaEntity;
import com.khanhd1nh.inventory.adapter.out.persistence.repository.InventoryItemJpaRepository;
import com.khanhd1nh.inventory.adapter.out.persistence.repository.InventoryReservationJpaRepository;
import com.khanhd1nh.inventory.domain.model.InventoryItem;
import com.khanhd1nh.inventory.domain.model.InventoryReservation;
import com.khanhd1nh.inventory.domain.port.out.InventoryPersistencePort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class InventoryPersistenceAdapter implements InventoryPersistencePort {

    private final InventoryItemJpaRepository itemJpaRepository;
    private final InventoryReservationJpaRepository reservationJpaRepository;
    private final InventoryMapper mapper;

    public InventoryPersistenceAdapter(InventoryItemJpaRepository itemJpaRepository,
                                       InventoryReservationJpaRepository reservationJpaRepository,
                                       InventoryMapper mapper) {
        this.itemJpaRepository = itemJpaRepository;
        this.reservationJpaRepository = reservationJpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<InventoryItem> findItemByProductId(UUID productId) {
        return itemJpaRepository.findById(productId).map(mapper::itemToDomain);
    }

    @Override
    public InventoryItem saveItem(InventoryItem item) {
        InventoryItemJpaEntity entity = mapper.itemToEntity(item);
        return mapper.itemToDomain(itemJpaRepository.save(entity));
    }

    @Override
    public Optional<InventoryReservation> findReservationByOrderId(UUID orderId) {
        return reservationJpaRepository.findByOrderId(orderId).map(mapper::reservationToDomain);
    }

    @Override
    public InventoryReservation saveReservation(InventoryReservation reservation) {
        InventoryReservationJpaEntity entity = mapper.reservationToEntity(reservation);
        reservationJpaRepository.findByOrderId(reservation.getOrderId()).ifPresent(existing -> {
            entity.getItems().forEach(i -> i.setReservation(entity));
        });
        entity.getItems().forEach(i -> i.setReservation(entity));
        return mapper.reservationToDomain(reservationJpaRepository.save(entity));
    }
}
