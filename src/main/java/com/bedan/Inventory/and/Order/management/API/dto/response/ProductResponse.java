package com.bedan.Inventory.and.Order.management.API.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {

    private Integer id;
    private String name;
    private String sku;
    private String description;
    private BigDecimal price;
    private Integer quantityInStock;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}