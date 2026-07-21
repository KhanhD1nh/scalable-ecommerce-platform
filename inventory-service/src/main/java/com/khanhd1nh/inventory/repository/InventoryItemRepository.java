package com.khanhd1nh.inventory.repository;

import com.khanhd1nh.inventory.domain.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, UUID> {
}
