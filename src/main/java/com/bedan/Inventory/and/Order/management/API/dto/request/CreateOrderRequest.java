package com.bedan.Inventory.and.Order.management.API.dto.request;

import com.bedan.Inventory.and.Order.management.API.validation.NoDuplicateProducts;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CreateOrderRequest {
    @NotNull(message = "Customer ID is required")
    private Integer customerId;

    @NotEmpty(message = "Order must contain at least one item")
    @NoDuplicateProducts
    @Valid
    private List<OrderItemRequest> items;
}