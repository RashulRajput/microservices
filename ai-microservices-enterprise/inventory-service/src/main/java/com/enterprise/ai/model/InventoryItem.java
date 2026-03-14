package com.enterprise.ai.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * Inventory record mapped to PostgreSQL via JPA.
 */
@Entity
@Table(name = "inventory")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, unique = true)
    private String productId;

    @Column(nullable = false)
    private int quantityAvailable;

    @Column(nullable = false)
    private int quantityReserved;

    @Column(nullable = false)
    private int reorderThreshold;

    @Column(nullable = false)
    private String warehouseLocation;

    private Instant lastUpdated;

    @PreUpdate
    @PrePersist
    public void touch() {
        this.lastUpdated = Instant.now();
    }

    public int getQuantityOnHand() {
        return quantityAvailable - quantityReserved;
    }
}
