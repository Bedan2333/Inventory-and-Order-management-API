package com.bedan.Inventory.and.Order.management.API.mapper;

import com.bedan.Inventory.and.Order.management.API.dto.request.CreateProductRequest;
import com.bedan.Inventory.and.Order.management.API.dto.request.UpdateProductRequest;
import com.bedan.Inventory.and.Order.management.API.dto.response.ProductResponse;
import com.bedan.Inventory.and.Order.management.API.model.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {
    public ProductResponse toResponse(Product product){
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .sku(product.getSku())
                .description(product.getDescription())
                .price(product.getPrice())
                .quantityInStock(product.getQuantityInStock())
                .active(product.isActive())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    public Product toEntity(CreateProductRequest request){
        return Product.builder()
                .name(request.getName())
                .sku(request.getSku())
                .description(request.getDescription())
                .price(request.getPrice())
                .quantityInStock(request.getQuantityInStock())
                .active(true)
                .build();
    }
    public void updateEntity(Product product, UpdateProductRequest request) {
        product.setName(request.getName());
        product.setSku(request.getSku());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setQuantityInStock(request.getQuantityInStock());
    }
}