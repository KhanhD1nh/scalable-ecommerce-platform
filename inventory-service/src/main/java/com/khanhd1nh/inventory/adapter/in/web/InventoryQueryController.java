package com.khanhd1nh.inventory.adapter.in.web;

import com.khanhd1nh.inventory.application.query.GetStockQueryHandler;
import com.khanhd1nh.inventory.domain.model.InventoryItem;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryQueryController {

    private final GetStockQueryHandler queryHandler;

    public InventoryQueryController(GetStockQueryHandler queryHandler) {
        this.queryHandler = queryHandler;
    }

    @GetMapping("/{productId}")
    public ResponseEntity<InventoryItem> getStock(@PathVariable UUID productId) {
        return ResponseEntity.ok(queryHandler.getStock(productId));
    }
}
