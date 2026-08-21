package com.bedan.Inventory.and.Order.management.API.repo;

import com.bedan.Inventory.and.Order.management.API.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepo  extends JpaRepository<Customer,Integer> {
    boolean existsByEmail(String email);
}