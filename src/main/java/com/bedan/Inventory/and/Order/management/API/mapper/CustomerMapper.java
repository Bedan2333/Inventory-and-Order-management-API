package com.bedan.Inventory.and.Order.management.API.mapper;

import com.bedan.Inventory.and.Order.management.API.dto.response.CustomerResponse;
import com.bedan.Inventory.and.Order.management.API.dto.response.ProductResponse;
import com.bedan.Inventory.and.Order.management.API.model.Customer;
import com.bedan.Inventory.and.Order.management.API.model.Product;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {
    public CustomerResponse toResponse(Customer customer){
        return CustomerResponse.builder()
                .id(customer.getId())
                .name(customer.getName())
                .email(customer.getEmail())
                .phoneNumber(customer.getPhoneNumber())
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .build();
    }
}
