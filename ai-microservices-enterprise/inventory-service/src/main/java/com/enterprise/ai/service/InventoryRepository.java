package com.enterprise.ai.service;

import com.enterprise.ai.model.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<InventoryItem, String> {
    Optional<InventoryItem> findByProductId(String productId);

    @Query("SELECT i FROM InventoryItem i WHERE i.quantityAvailable <= i.reorderThreshold")
    List<InventoryItem> findLowStockItems();

    @Modifying
    @Transactional
    @Query("UPDATE InventoryItem i SET i.quantityAvailable = i.quantityAvailable - :qty WHERE i.productId = :productId AND i.quantityAvailable >= :qty")
    int decrementStock(String productId, int qty);
}
