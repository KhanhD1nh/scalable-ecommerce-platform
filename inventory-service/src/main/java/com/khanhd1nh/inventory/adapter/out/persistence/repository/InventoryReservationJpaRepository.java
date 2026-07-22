package com.khanhd1nh.inventory.adapter.out.persistence.repository;

import com.khanhd1nh.inventory.adapter.out.persistence.entity.InventoryReservationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface InventoryReservationJpaRepository extends JpaRepository<InventoryReservationJpaEntity, UUID> {
    Optional<InventoryReservationJpaEntity> findByOrderId(UUID orderId);
}
