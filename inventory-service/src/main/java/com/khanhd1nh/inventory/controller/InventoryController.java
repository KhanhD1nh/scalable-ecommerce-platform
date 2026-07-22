package com.khanhd1nh.inventory.controller;

import com.khanhd1nh.inventory.domain.InventoryItem;
import com.khanhd1nh.inventory.domain.InventoryReservation;
import com.khanhd1nh.inventory.dto.ReserveStockRequest;
import com.khanhd1nh.inventory.dto.SetStockRequest;
import com.khanhd1nh.inventory.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping("/set")
    public ResponseEntity<InventoryItem> setStock(@Valid @RequestBody SetStockRequest request) {
        return ResponseEntity.ok(inventoryService.setStock(request));
    }

    @GetMapping("/{productId}")
    public ResponseEntity<InventoryItem> getStock(@PathVariable("productId") UUID productId) {
        return ResponseEntity.ok(inventoryService.getStock(productId));
    }

    @PostMapping("/reserve")
    public ResponseEntity<InventoryReservation> reserveStock(@Valid @RequestBody ReserveStockRequest request) {
        return ResponseEntity.ok(inventoryService.reserveStock(request));
    }

    @PostMapping("/release/{orderId}")
    public ResponseEntity<InventoryReservation> releaseStock(@PathVariable("orderId") UUID orderId) {
        return ResponseEntity.ok(inventoryService.releaseStock(orderId));
    }

    @PostMapping("/commit/{orderId}")
    public ResponseEntity<InventoryReservation> commitStock(@PathVariable("orderId") UUID orderId) {
        return ResponseEntity.ok(inventoryService.commitStock(orderId));
    }
}

