package com.bedan.Inventory.and.Order.management.API.service;

import com.bedan.Inventory.and.Order.management.API.dto.request.CreateOrderRequest;
import com.bedan.Inventory.and.Order.management.API.dto.request.OrderItemRequest;
import com.bedan.Inventory.and.Order.management.API.dto.response.OrderResponse;
import com.bedan.Inventory.and.Order.management.API.exception.InsufficientStockException;
import com.bedan.Inventory.and.Order.management.API.exception.InvalidOrderStatusTransitionException;
import com.bedan.Inventory.and.Order.management.API.exception.ResourceNotFoundException;
import com.bedan.Inventory.and.Order.management.API.mapper.OrderMapper;
import com.bedan.Inventory.and.Order.management.API.model.*;
import com.bedan.Inventory.and.Order.management.API.repo.CustomerRepo;
import com.bedan.Inventory.and.Order.management.API.repo.OrderRepo;
import com.bedan.Inventory.and.Order.management.API.repo.ProductRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepo orderRepo;
    private final CustomerRepo customerRepo;
    private final ProductRepo productRepo;
    private final OrderMapper orderMapper;

    private String generateOrderNumber() {
        String orderNumber;
        do {
            orderNumber = "ORD-" + UUID.randomUUID()
                    .toString()
                    .substring(0, 8)
                    .toUpperCase();
        } while (orderRepo.existsByOrderNumber(orderNumber));
        return orderNumber;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        Customer customer = customerRepo.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + request.getCustomerId()));

        // Guard against duplicate product IDs within the same order
        Set<Integer> productIds = new HashSet<>();
        for (OrderItemRequest itemRequest : request.getItems()) {
            if (!productIds.add(itemRequest.getProductId())) {
                throw new InvalidOrderStatusTransitionException(
                        "Product with id: " + itemRequest.getProductId()
                                + " is duplicated in the order items");
            }
        }

        Order order = new Order();
        order.setCustomer(customer);
        order.setStatus(OrderStatus.PENDING);
        order.setOrderNumber(generateOrderNumber());
        order.setTotalAmount(BigDecimal.ZERO);

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest : request.getItems()) {
            Product product = productRepo.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found with id: " + itemRequest.getProductId()));

            if (!product.isActive()) {
                throw new InvalidOrderStatusTransitionException(
                        "Product " + product.getSku() + " is not active and cannot be ordered");
            }

            if (product.getQuantityInStock() < itemRequest.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for product " + product.getSku());
            }

            BigDecimal unitPrice = product.getPrice();
            BigDecimal subtotal = unitPrice.multiply(
                    BigDecimal.valueOf(itemRequest.getQuantity()));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setUnitPrice(unitPrice);
            orderItem.setSubtotal(subtotal);

            order.getItems().add(orderItem);
            totalAmount = totalAmount.add(subtotal);

            product.setQuantityInStock(
                    product.getQuantityInStock() - itemRequest.getQuantity());
        }

        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepo.save(order);
        return orderMapper.toResponse(savedOrder);
    }

    public List<OrderResponse> getAllOrders() {
        return orderRepo.findAll()
                .stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    public List<OrderResponse> getOrdersByStatus(OrderStatus status) {
        return orderRepo.findByStatus(status)
                .stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    public List<OrderResponse> getOrdersByCustomer(Integer customerId) {
        return orderRepo.findByCustomerId(customerId)
                .stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    public OrderResponse getOrderById(Integer id) {
        Order order = orderRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with id: " + id));
        return orderMapper.toResponse(order);
    }

    @Transactional
    public OrderResponse confirmOrder(Integer id) {
        Order order = findOrder(id);

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new InvalidOrderStatusTransitionException(
                    "Cannot confirm order with status " + order.getStatus()
                            + ". Only PENDING orders can be confirmed.");
        }

        order.setStatus(OrderStatus.CONFIRMED);
        return orderMapper.toResponse(orderRepo.save(order));
    }

    @Transactional
    public OrderResponse completeOrder(Integer id) {
        Order order = findOrder(id);

        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new InvalidOrderStatusTransitionException(
                    "Cannot complete order with status " + order.getStatus()
                            + ". Only CONFIRMED orders can be completed.");
        }

        order.setStatus(OrderStatus.COMPLETED);
        return orderMapper.toResponse(orderRepo.save(order));
    }

    @Transactional
    public OrderResponse cancelOrder(Integer id) {
        Order order = findOrder(id);

        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw new InvalidOrderStatusTransitionException(
                    "Cannot cancel a COMPLETED order.");
        }

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderStatusTransitionException(
                    "Order is already CANCELLED.");
        }

        // Restore stock for all items
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setQuantityInStock(
                    product.getQuantityInStock() + item.getQuantity());
        }

        order.setStatus(OrderStatus.CANCELLED);
        return orderMapper.toResponse(orderRepo.save(order));
    }

    private Order findOrder(Integer id) {
        return orderRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with id: " + id));
    }
}