package com.khanhd1nh.inventory.application.query;

import com.khanhd1nh.inventory.domain.model.InventoryItem;
import com.khanhd1nh.inventory.domain.port.out.InventoryPersistencePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class GetStockQueryHandler {

    private final InventoryPersistencePort persistencePort;

    public GetStockQueryHandler(InventoryPersistencePort persistencePort) {
        this.persistencePort = persistencePort;
    }

    public InventoryItem getStock(UUID productId) {
        return persistencePort.findItemByProductId(productId)
                .orElseThrow(() -> new IllegalArgumentException("Inventory item not found for product: " + productId));
    }
}
