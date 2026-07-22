package com.khanhd1nh.inventory.adapter.out.persistence.repository;

import com.khanhd1nh.inventory.adapter.out.persistence.entity.InventoryItemJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface InventoryItemJpaRepository extends JpaRepository<InventoryItemJpaEntity, UUID> {
}
