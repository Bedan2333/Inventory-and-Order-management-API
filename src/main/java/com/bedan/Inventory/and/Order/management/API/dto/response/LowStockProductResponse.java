package com.bedan.Inventory.and.Order.management.API.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class LowStockProductResponse {
    private Integer id;
    private String name;
    private String sku;
    private BigDecimal price;
    private Integer quantityInStock;
}
