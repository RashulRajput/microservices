package com.enterprise.ai.service;

import com.enterprise.ai.model.InventoryItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Inventory management — stock checks, reservations, and reorder alerting.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public Optional<InventoryItem> getByProductId(String productId) {
        return inventoryRepository.findByProductId(productId);
    }

    public List<InventoryItem> getAll() {
        return inventoryRepository.findAll();
    }

    public List<InventoryItem> getLowStock() {
        return inventoryRepository.findLowStockItems();
    }

    public boolean isAvailable(String productId, int qty) {
        return inventoryRepository.findByProductId(productId)
                .map(i -> i.getQuantityOnHand() >= qty)
                .orElse(false);
    }

    @Transactional
    public boolean reserve(String productId, int qty) {
        int updated = inventoryRepository.decrementStock(productId, qty);
        if (updated == 0) {
            log.warn("Insufficient stock for productId={} qty={}", productId, qty);
            return false;
        }
        log.info("Reserved {} units of productId={}", qty, productId);
        return true;
    }

    public InventoryItem save(InventoryItem item) {
        return inventoryRepository.save(item);
    }
}
