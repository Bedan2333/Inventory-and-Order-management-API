package com.bedan.Inventory.and.Order.management.API.repo;

import com.bedan.Inventory.and.Order.management.API.model.Order;
import com.bedan.Inventory.and.Order.management.API.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepo extends JpaRepository<Order,Integer> {
    boolean existsByOrderNumber(String orderNumber);
    List<Order> findByStatus(OrderStatus status);
    List<Order> findByCustomerId(Integer customerId);
    long countByStatus(OrderStatus status);
}