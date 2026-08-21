package com.bedan.Inventory.and.Order.management.API.controller;

import com.bedan.Inventory.and.Order.management.API.dto.request.CreateCustomerRequest;
import com.bedan.Inventory.and.Order.management.API.dto.request.UpdateCustomerRequest;
import com.bedan.Inventory.and.Order.management.API.dto.response.CustomerResponse;
import com.bedan.Inventory.and.Order.management.API.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/customers")

public class CustomerController {
    private final CustomerService customerService;

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CreateCustomerRequest request){
        CustomerResponse response = customerService.createCustomer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers(){
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable Integer id){
        return ResponseEntity.ok(customerService.getCustomerById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(@PathVariable Integer id, @Valid @RequestBody UpdateCustomerRequest request){
        return ResponseEntity.ok(customerService.updateCustomer(id,request));
    }
}
