package com.bedan.Inventory.and.Order.management.API.controller;

import com.bedan.Inventory.and.Order.management.API.dto.request.CreateOrderRequest;
import com.bedan.Inventory.and.Order.management.API.dto.response.OrderResponse;
import com.bedan.Inventory.and.Order.management.API.model.OrderStatus;
import com.bedan.Inventory.and.Order.management.API.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request){
        OrderResponse response=orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<Iterable<OrderResponse>> getAllOrders(
            @RequestParam(required=false) OrderStatus status,
            @RequestParam(required=false)Integer customerId){
        if(status!=null){
            return ResponseEntity.ok(orderService.getOrdersByStatus(status));
        }
        if(customerId!=null){
            return ResponseEntity.ok(orderService.getOrdersByCustomer(customerId));
        }
        return ResponseEntity.ok(orderService.getAllOrders());
    }
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Integer id){
        return ResponseEntity.ok(orderService.getOrderById(id));
    }
    @PatchMapping("/{id}/confirm")
    public ResponseEntity<OrderResponse> confirmOrder(@PathVariable Integer id){
        return ResponseEntity.ok(orderService.confirmOrder(id));
    }
    @PatchMapping("/{id}/complete")
    public ResponseEntity<OrderResponse> completeOrder(@PathVariable Integer id){
        return ResponseEntity.ok(orderService.completeOrder(id));
    }
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable Integer id){
        return ResponseEntity.ok(orderService.cancelOrder(id));
    }
}
