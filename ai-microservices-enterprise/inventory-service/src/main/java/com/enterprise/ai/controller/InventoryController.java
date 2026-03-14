package com.enterprise.ai.controller;

import com.enterprise.ai.model.InventoryItem;
import com.enterprise.ai.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST endpoints for stock-level management.
 */
@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    public ResponseEntity<List<InventoryItem>> getAll() {
        return ResponseEntity.ok(inventoryService.getAll());
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<InventoryItem> getByProduct(@PathVariable String productId) {
        return inventoryService.getByProductId(productId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/product/{productId}/available")
    public ResponseEntity<Map<String, Object>> checkAvailability(
            @PathVariable String productId,
            @RequestParam(defaultValue = "1") int qty) {

        boolean available = inventoryService.isAvailable(productId, qty);
        return ResponseEntity.ok(Map.of(
                "productId", productId,
                "requestedQty", qty,
                "available", available
        ));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<InventoryItem>> getLowStock() {
        return ResponseEntity.ok(inventoryService.getLowStock());
    }

    @PostMapping("/reserve")
    public ResponseEntity<Map<String, Object>> reserve(@RequestBody Map<String, Object> req) {
        String productId = (String) req.get("productId");
        int qty = (int) req.get("quantity");
        boolean success = inventoryService.reserve(productId, qty);
        return ResponseEntity.ok(Map.of("productId", productId, "reserved", success));
    }

    @PostMapping
    public ResponseEntity<InventoryItem> create(@RequestBody InventoryItem item) {
        return ResponseEntity.ok(inventoryService.save(item));
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Inventory service is UP");
    }
}
