package com.bedan.Inventory.and.Order.management.API.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class  UpdateProductRequest {
    @NotBlank(message = "Name cannot be blank")
    private String name;
    @NotBlank(message="SKU cannot be blank")
    private String sku;
    private String description;
    @NotNull(message = "Price is required")
    @Positive(message = "Price must be greater than zero")
    private BigDecimal price;
    @NotNull(message = "Quantity in stock is required")
    @PositiveOrZero(message = "Quantity in stock cannot be negative")
    private Integer quantityInStock;
}