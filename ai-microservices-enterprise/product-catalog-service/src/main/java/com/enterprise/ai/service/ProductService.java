package com.enterprise.ai.service;

import com.enterprise.ai.model.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Business logic for product catalogue CRUD operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public List<Product> getAllActive() {
        return productRepository.findByActiveTrue();
    }

    public Optional<Product> getById(String id) {
        return productRepository.findById(id);
    }

    public List<Product> getByCategory(String category) {
        return productRepository.findByCategory(category);
    }

    public List<Product> search(String keyword) {
        return productRepository.findByNameContainingIgnoreCase(keyword);
    }

    public Product create(Product product) {
        product.setCreatedAt(Instant.now());
        product.setUpdatedAt(Instant.now());
        product.setActive(true);
        Product saved = productRepository.save(product);
        log.info("Created product id={} name={}", saved.getId(), saved.getName());
        return saved;
    }

    public Optional<Product> update(String id, Product updated) {
        return productRepository.findById(id).map(existing -> {
            existing.setName(updated.getName());
            existing.setDescription(updated.getDescription());
            existing.setPrice(updated.getPrice());
            existing.setCategory(updated.getCategory());
            existing.setStockQuantity(updated.getStockQuantity());
            existing.setTags(updated.getTags());
            existing.setUpdatedAt(Instant.now());
            return productRepository.save(existing);
        });
    }

    public void deactivate(String id) {
        productRepository.findById(id).ifPresent(p -> {
            p.setActive(false);
            p.setUpdatedAt(Instant.now());
            productRepository.save(p);
            log.info("Deactivated product id={}", id);
        });
    }
}
