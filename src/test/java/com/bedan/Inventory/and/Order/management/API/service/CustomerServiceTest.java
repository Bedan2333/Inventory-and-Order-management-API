package com.bedan.Inventory.and.Order.management.API.service;

import com.bedan.Inventory.and.Order.management.API.dto.request.CreateCustomerRequest;
import com.bedan.Inventory.and.Order.management.API.dto.response.CustomerResponse;
import com.bedan.Inventory.and.Order.management.API.exception.DuplicateResourceException;
import com.bedan.Inventory.and.Order.management.API.mapper.CustomerMapper;
import com.bedan.Inventory.and.Order.management.API.model.Customer;
import com.bedan.Inventory.and.Order.management.API.repo.CustomerRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceTest {
    @Mock
    private CustomerRepo customerRepo;
    @Mock
    private CustomerMapper customerMapper;
    @InjectMocks
    private CustomerService customerService;

    @Test
    void shouldCreateCustomer(){
        CreateCustomerRequest request = new CreateCustomerRequest();
        request.setName("Bedan");
        request.setEmail("bedan911@gmail.com");
        request.setPhoneNumber("0123456789");

        Customer customer = new Customer();
        customer.setName("Bedan");
        customer.setEmail("bedan911@gmail.com");
        customer.setPhoneNumber("0123456789");

        Customer savedCustomer = new Customer();
        customer.setId(1);
        customer.setName("Bedan");
        customer.setEmail("bedan911@gmail.com");
        customer.setPhoneNumber("0123456789");

        CustomerResponse response = new CustomerResponse();
        response.setId(1);
        response.setName("Bedan");
        response.setEmail("bedan911@gmail.com");
        response.setPhoneNumber("0123456789");

        when(customerRepo.existsByEmail("bedan911@gmail.com")).thenReturn(false);
        when(customerRepo.save(any(Customer.class))).thenReturn(savedCustomer);
        when(customerMapper.toResponse(savedCustomer)).thenReturn(response);

        CustomerResponse result = customerService.createCustomer(request);

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Bedan", result.getName());
        assertEquals("bedan911@gmail.com", result.getEmail());

        verify(customerRepo).existsByEmail("bedan911@gmail.com");
        verify(customerRepo).save(any(Customer.class));
        verify(customerMapper).toResponse(savedCustomer);

    }

    @Test
    void shouldRejectDuplicateEmail(){
        CreateCustomerRequest request = new CreateCustomerRequest();
        request.setName("Jane Doe");
        request.setEmail("jane@example.com");
        request.setPhoneNumber("0712345678");

        when(customerRepo.existsByEmail("jane@example.com"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> customerService.createCustomer(request)
        );

        verify(customerRepo).existsByEmail("jane@example.com");
        verify(customerRepo, never()).save(any(Customer.class));
        verify(customerMapper, never()).toResponse(any(Customer.class));
    }
}
