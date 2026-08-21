package com.bedan.Inventory.and.Order.management.API.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemResponse {

    private Integer id;

    private ProductResponse product;

    private Integer quantity;

    private BigDecimal unitPrice;

    private BigDecimal subtotal;
}