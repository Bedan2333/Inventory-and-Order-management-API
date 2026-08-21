package com.bedan.Inventory.and.Order.management.API.service;

import com.bedan.Inventory.and.Order.management.API.dto.request.CreateCustomerRequest;
import com.bedan.Inventory.and.Order.management.API.dto.request.UpdateCustomerRequest;
import com.bedan.Inventory.and.Order.management.API.dto.response.CustomerResponse;
import com.bedan.Inventory.and.Order.management.API.exception.DuplicateResourceException;
import com.bedan.Inventory.and.Order.management.API.exception.ResourceNotFoundException;
import com.bedan.Inventory.and.Order.management.API.mapper.CustomerMapper;
import com.bedan.Inventory.and.Order.management.API.model.Customer;
import com.bedan.Inventory.and.Order.management.API.repo.CustomerRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {
    private final CustomerRepo customerRepo;
    private final CustomerMapper customerMapper;

    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        if (customerRepo.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "A customer with email '" + request.getEmail() + "' already exists");
        }

        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhoneNumber(request.getPhoneNumber());

        Customer savedCustomer = customerRepo.save(customer);
        return customerMapper.toResponse(savedCustomer);
    }

    public List<CustomerResponse> getAllCustomers() {
        return customerRepo.findAll()
                .stream()
                .map(customerMapper::toResponse)
                .toList();
    }

    public CustomerResponse getCustomerById(Integer id) {
        Customer customer = customerRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + id));
        return customerMapper.toResponse(customer);
    }

    public CustomerResponse updateCustomer(Integer id, UpdateCustomerRequest request) {
        Customer existingCustomer = customerRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + id));

        if (customerRepo.existsByEmail(request.getEmail()) &&
                !existingCustomer.getEmail().equals(request.getEmail())) {
            throw new DuplicateResourceException(
                    "A customer with email '" + request.getEmail() + "' already exists");
        }

        existingCustomer.setName(request.getName());
        existingCustomer.setEmail(request.getEmail());
        existingCustomer.setPhoneNumber(request.getPhoneNumber());

        Customer updatedCustomer = customerRepo.save(existingCustomer);
        return customerMapper.toResponse(updatedCustomer);
    }
}