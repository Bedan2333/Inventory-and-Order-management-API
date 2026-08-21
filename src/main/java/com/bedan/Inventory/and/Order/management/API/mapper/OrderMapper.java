package com.bedan.Inventory.and.Order.management.API.mapper;

import com.bedan.Inventory.and.Order.management.API.dto.response.OrderResponse;
import com.bedan.Inventory.and.Order.management.API.model.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderMapper {
    public final CustomerMapper customerMapper;
    public final OrderItemMapper orderItemMapper;
    public OrderResponse toResponse(Order order){
        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .customer(customerMapper.toResponse(order.getCustomer()))
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .items(order.getItems().stream().map(orderItemMapper::toResponse).toList())
                .build();
    }
}
