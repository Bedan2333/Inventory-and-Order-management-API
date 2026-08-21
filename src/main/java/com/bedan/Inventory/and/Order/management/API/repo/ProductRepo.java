package com.bedan.Inventory.and.Order.management.API.repo;

import com.bedan.Inventory.and.Order.management.API.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepo extends JpaRepository<Product,Integer> {
    boolean existsBySku(String sku);
    List<Product> findByActiveTrueAndQuantityInStockLessThanEqual(Integer threshold);
    List<Product> findByActive(boolean active);
    List<Product> findByNameContainingIgnoreCase(String name);
    List<Product> findByActiveAndNameContainingIgnoreCase(boolean active, String name);
}