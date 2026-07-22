package com.khanhd1nh.inventory.adapter.in.web;

import com.khanhd1nh.inventory.application.command.InventoryCommandHandler;
import com.khanhd1nh.inventory.application.command.ReserveStockCommand;
import com.khanhd1nh.inventory.domain.model.InventoryItem;
import com.khanhd1nh.inventory.domain.model.InventoryReservation;
import com.khanhd1nh.inventory.dto.ReserveStockRequest;
import com.khanhd1nh.inventory.dto.SetStockRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryCommandController {

    private final InventoryCommandHandler commandHandler;

    public InventoryCommandController(InventoryCommandHandler commandHandler) {
        this.commandHandler = commandHandler;
    }

    @PostMapping("/set")
    public ResponseEntity<InventoryItem> setStock(@Valid @RequestBody SetStockRequest request) {
        return ResponseEntity.ok(commandHandler.setStock(request.getProductId(), request.getQuantity()));
    }

    @PostMapping("/reserve")
    public ResponseEntity<InventoryReservation> reserveStock(@Valid @RequestBody ReserveStockRequest request) {
        var items = request.getItems().stream()
                .map(i -> new ReserveStockCommand.ReservationItemCommand(i.getProductId(), i.getQuantity()))
                .toList();
        return ResponseEntity.ok(commandHandler.reserveStock(request.getOrderId(), items));
    }

    @PostMapping("/release/{orderId}")
    public ResponseEntity<InventoryReservation> releaseStock(@PathVariable UUID orderId) {
        return ResponseEntity.ok(commandHandler.releaseStock(orderId));
    }

    @PostMapping("/commit/{orderId}")
    public ResponseEntity<InventoryReservation> commitStock(@PathVariable UUID orderId) {
        return ResponseEntity.ok(commandHandler.commitStock(orderId));
    }
}
