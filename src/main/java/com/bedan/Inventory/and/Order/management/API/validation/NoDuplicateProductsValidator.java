package com.bedan.Inventory.and.Order.management.API.validation;

import com.bedan.Inventory.and.Order.management.API.dto.request.OrderItemRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

//Validates that a list of OrderItemRequest does not contain duplicate product IDs.
public class NoDuplicateProductsValidator implements ConstraintValidator<NoDuplicateProducts, List<OrderItemRequest>> {

    @Override
    public boolean isValid(List<OrderItemRequest> items, ConstraintValidatorContext context) {
        if (items == null || items.isEmpty()) {
            return true; // Let @NotEmpty or @NotNull handle empty/null collections
        }

        Set<Integer> productIds = new HashSet<>();
        for (OrderItemRequest item : items) {
            if (item != null && item.getProductId() != null) {
                if (!productIds.add(item.getProductId())) {
                    return false; // Duplicate productId found
                }
            }
        }
        return true;
    }
}
