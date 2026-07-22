package com.khanhd1nh.inventory.adapter.out.persistence;

import com.khanhd1nh.inventory.adapter.out.persistence.entity.InventoryItemJpaEntity;
import com.khanhd1nh.inventory.adapter.out.persistence.entity.InventoryReservationItemJpaEntity;
import com.khanhd1nh.inventory.adapter.out.persistence.entity.InventoryReservationJpaEntity;
import com.khanhd1nh.inventory.domain.model.InventoryItem;
import com.khanhd1nh.inventory.domain.model.InventoryReservation;
import com.khanhd1nh.inventory.domain.model.ReservationStatus;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InventoryMapper {

    public InventoryItem itemToDomain(InventoryItemJpaEntity entity) {
        return new InventoryItem(
                entity.getProductId(),
                entity.getAvailableQuantity(),
                entity.getReservedQuantity(),
                entity.getVersion()
        );
    }

    public InventoryItemJpaEntity itemToEntity(InventoryItem domain) {
        InventoryItemJpaEntity entity = new InventoryItemJpaEntity();
        entity.setProductId(domain.getProductId());
        entity.setAvailableQuantity(domain.getAvailableQuantity());
        entity.setReservedQuantity(domain.getReservedQuantity());
        entity.setVersion(domain.getVersion());
        entity.setUpdatedAt(domain.getUpdatedAt());
        return entity;
    }

    public InventoryReservation reservationToDomain(InventoryReservationJpaEntity entity) {
        List<InventoryReservation.ReservationItem> items = entity.getItems().stream()
                .map(i -> new InventoryReservation.ReservationItem(i.getId(), i.getProductId(), i.getQuantity()))
                .toList();

        return InventoryReservation.reconstitute(
                entity.getId(),
                entity.getOrderId(),
                ReservationStatus.valueOf(entity.getStatus()),
                items,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public InventoryReservationJpaEntity reservationToEntity(InventoryReservation domain) {
        InventoryReservationJpaEntity entity = new InventoryReservationJpaEntity();
        entity.setId(domain.getId());
        entity.setOrderId(domain.getOrderId());
        entity.setStatus(domain.getStatus().name());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());

        List<InventoryReservationItemJpaEntity> itemEntities = domain.getItems().stream()
                .map(i -> {
                    InventoryReservationItemJpaEntity itemEntity = new InventoryReservationItemJpaEntity();
                    itemEntity.setId(i.id());
                    itemEntity.setReservation(entity);
                    itemEntity.setProductId(i.productId());
                    itemEntity.setQuantity(i.quantity());
                    return itemEntity;
                }).toList();

        entity.setItems(itemEntities);
        return entity;
    }
}
