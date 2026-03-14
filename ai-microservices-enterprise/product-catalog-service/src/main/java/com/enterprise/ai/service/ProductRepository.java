package com.enterprise.ai.service;

import com.enterprise.ai.model.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {
    List<Product> findByCategory(String category);
    List<Product> findByActiveTrue();
    List<Product> findByNameContainingIgnoreCase(String keyword);
}
