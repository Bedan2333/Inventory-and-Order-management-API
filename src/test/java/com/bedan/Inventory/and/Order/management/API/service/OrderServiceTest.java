package com.bedan.Inventory.and.Order.management.API.service;

import com.bedan.Inventory.and.Order.management.API.dto.request.CreateOrderRequest;
import com.bedan.Inventory.and.Order.management.API.dto.request.OrderItemRequest;
import com.bedan.Inventory.and.Order.management.API.dto.response.OrderResponse;
import com.bedan.Inventory.and.Order.management.API.exception.InsufficientStockException;
import com.bedan.Inventory.and.Order.management.API.exception.InvalidOrderStatusTransitionException;
import com.bedan.Inventory.and.Order.management.API.exception.ResourceNotFoundException;
import com.bedan.Inventory.and.Order.management.API.mapper.OrderMapper;
import com.bedan.Inventory.and.Order.management.API.model.Customer;
import com.bedan.Inventory.and.Order.management.API.model.Order;
import com.bedan.Inventory.and.Order.management.API.model.OrderItem;
import com.bedan.Inventory.and.Order.management.API.model.OrderStatus;
import com.bedan.Inventory.and.Order.management.API.model.Product;
import com.bedan.Inventory.and.Order.management.API.repo.CustomerRepo;
import com.bedan.Inventory.and.Order.management.API.repo.OrderRepo;
import com.bedan.Inventory.and.Order.management.API.repo.ProductRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepo orderRepo;

    @Mock
    private CustomerRepo customerRepo;

    @Mock
    private ProductRepo productRepo;

    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private OrderService orderService;


    @Test
    void createOrder_shouldCreateOrderSuccessfully() {

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId(1);

        OrderItemRequest itemRequest = new OrderItemRequest();
        itemRequest.setProductId(1);
        itemRequest.setQuantity(2);

        request.setItems(List.of(itemRequest));

        Customer customer = new Customer();
        customer.setId(1);
        customer.setName("Jane Doe");

        Product product = new Product();
        product.setId(1);
        product.setName("Keyboard");
        product.setSku("KEYBOARD-001");
        product.setPrice(new BigDecimal("3500"));
        product.setQuantityInStock(10);
        product.setActive(true);

        OrderResponse response = new OrderResponse();

        when(customerRepo.findById(1))
                .thenReturn(Optional.of(customer));

        when(productRepo.findById(1))
                .thenReturn(Optional.of(product));

        when(orderRepo.existsByOrderNumber(anyString()))
                .thenReturn(false);

        when(orderRepo.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(orderMapper.toResponse(any(Order.class)))
                .thenReturn(response);

        OrderResponse result = orderService.createOrder(request);

        assertNotNull(result);
        assertEquals(8, product.getQuantityInStock());

        verify(customerRepo).findById(1);
        verify(productRepo).findById(1);
        verify(orderRepo).existsByOrderNumber(anyString());
        verify(orderRepo).save(any(Order.class));
        verify(orderMapper).toResponse(any(Order.class));
    }


    @Test
    void createOrder_shouldRejectInsufficientStock() {

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId(1);

        OrderItemRequest itemRequest = new OrderItemRequest();
        itemRequest.setProductId(1);
        itemRequest.setQuantity(10);

        request.setItems(List.of(itemRequest));

        Customer customer = new Customer();
        customer.setId(1);

        Product product = new Product();
        product.setId(1);
        product.setSku("SKU001");
        product.setPrice(new BigDecimal("1000"));
        product.setQuantityInStock(5);
        product.setActive(true);

        when(customerRepo.findById(1))
                .thenReturn(Optional.of(customer));

        when(productRepo.findById(1))
                .thenReturn(Optional.of(product));

        when(orderRepo.existsByOrderNumber(anyString()))
                .thenReturn(false);

        assertThrows(
                InsufficientStockException.class,
                () -> orderService.createOrder(request)
        );

        assertEquals(5, product.getQuantityInStock());

        verify(orderRepo, never()).save(any(Order.class));
    }


    @Test
    void createOrder_shouldReduceStock() {

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId(1);

        OrderItemRequest itemRequest = new OrderItemRequest();
        itemRequest.setProductId(1);
        itemRequest.setQuantity(3);

        request.setItems(List.of(itemRequest));

        Customer customer = new Customer();
        customer.setId(1);

        Product product = new Product();
        product.setId(1);
        product.setSku("SKU001");
        product.setPrice(new BigDecimal("2000"));
        product.setQuantityInStock(10);
        product.setActive(true);

        when(customerRepo.findById(1))
                .thenReturn(Optional.of(customer));

        when(productRepo.findById(1))
                .thenReturn(Optional.of(product));

        when(orderRepo.existsByOrderNumber(anyString()))
                .thenReturn(false);

        when(orderRepo.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(orderMapper.toResponse(any(Order.class)))
                .thenReturn(new OrderResponse());

        orderService.createOrder(request);

        assertEquals(7, product.getQuantityInStock());
    }


    @Test
    void createOrder_shouldCalculateCorrectOrderTotal() {

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId(1);

        OrderItemRequest item1 = new OrderItemRequest();
        item1.setProductId(1);
        item1.setQuantity(2);

        OrderItemRequest item2 = new OrderItemRequest();
        item2.setProductId(2);
        item2.setQuantity(3);

        request.setItems(List.of(item1, item2));

        Customer customer = new Customer();
        customer.setId(1);

        Product product1 = new Product();
        product1.setId(1);
        product1.setSku("SKU001");
        product1.setPrice(new BigDecimal("1000"));
        product1.setQuantityInStock(10);
        product1.setActive(true);

        Product product2 = new Product();
        product2.setId(2);
        product2.setSku("SKU002");
        product2.setPrice(new BigDecimal("500"));
        product2.setQuantityInStock(10);
        product2.setActive(true);

        when(customerRepo.findById(1))
                .thenReturn(Optional.of(customer));

        when(productRepo.findById(1))
                .thenReturn(Optional.of(product1));

        when(productRepo.findById(2))
                .thenReturn(Optional.of(product2));

        when(orderRepo.existsByOrderNumber(anyString()))
                .thenReturn(false);

        when(orderRepo.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(orderMapper.toResponse(any(Order.class)))
                .thenReturn(new OrderResponse());

        orderService.createOrder(request);

        ArgumentCaptor<Order> orderCaptor =
                ArgumentCaptor.forClass(Order.class);

        verify(orderRepo).save(orderCaptor.capture());

        Order savedOrder = orderCaptor.getValue();

        assertEquals(
                new BigDecimal("3500"),
                savedOrder.getTotalAmount()
        );
    }


    @Test
    void confirmOrder_shouldConfirmPendingOrder() {

        Order order = new Order();
        order.setId(1);
        order.setStatus(OrderStatus.PENDING);

        OrderResponse response = new OrderResponse();

        when(orderRepo.findById(1))
                .thenReturn(Optional.of(order));

        when(orderRepo.save(order))
                .thenReturn(order);

        when(orderMapper.toResponse(order))
                .thenReturn(response);

        OrderResponse result = orderService.confirmOrder(1);

        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
        assertEquals(response, result);

        verify(orderRepo).save(order);
    }


    @Test
    void confirmOrder_shouldRejectInvalidStatusTransition() {

        Order order = new Order();
        order.setId(1);
        order.setStatus(OrderStatus.COMPLETED);

        when(orderRepo.findById(1))
                .thenReturn(Optional.of(order));

        assertThrows(
                InvalidOrderStatusTransitionException.class,
                () -> orderService.confirmOrder(1)
        );

        verify(orderRepo, never()).save(any(Order.class));
    }


    @Test
    void completeOrder_shouldCompleteConfirmedOrder() {

        Order order = new Order();
        order.setId(1);
        order.setStatus(OrderStatus.CONFIRMED);

        OrderResponse response = new OrderResponse();

        when(orderRepo.findById(1))
                .thenReturn(Optional.of(order));

        when(orderRepo.save(order))
                .thenReturn(order);

        when(orderMapper.toResponse(order))
                .thenReturn(response);

        OrderResponse result = orderService.completeOrder(1);

        assertEquals(OrderStatus.COMPLETED, order.getStatus());
        assertEquals(response, result);

        verify(orderRepo).save(order);
    }


    @Test
    void cancelOrder_shouldRestoreStock() {

        Product product = new Product();
        product.setId(1);
        product.setQuantityInStock(5);

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(3);

        Order order = new Order();
        order.setId(1);
        order.setStatus(OrderStatus.PENDING);
        order.setItems(List.of(item));

        OrderResponse response = new OrderResponse();

        when(orderRepo.findById(1))
                .thenReturn(Optional.of(order));

        when(orderRepo.save(order))
                .thenReturn(order);

        when(orderMapper.toResponse(order))
                .thenReturn(response);

        orderService.cancelOrder(1);

        assertEquals(8, product.getQuantityInStock());
        assertEquals(OrderStatus.CANCELLED, order.getStatus());

        verify(orderRepo).save(order);
    }


    @Test
    void cancelOrder_shouldRejectCompletedOrder() {

        Order order = new Order();
        order.setId(1);
        order.setStatus(OrderStatus.COMPLETED);

        when(orderRepo.findById(1))
                .thenReturn(Optional.of(order));

        assertThrows(
                InvalidOrderStatusTransitionException.class,
                () -> orderService.cancelOrder(1)
        );

        verify(orderRepo, never()).save(any(Order.class));
    }


    @Test
    void createOrder_shouldRejectWhenProductDoesNotExist() {

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId(1);

        OrderItemRequest itemRequest = new OrderItemRequest();
        itemRequest.setProductId(999);
        itemRequest.setQuantity(2);

        request.setItems(List.of(itemRequest));

        Customer customer = new Customer();
        customer.setId(1);

        when(customerRepo.findById(1))
                .thenReturn(Optional.of(customer));

        when(productRepo.findById(999))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.createOrder(request)
        );

        verify(orderRepo, never()).save(any(Order.class));
    }


    @Test
    void createOrder_shouldRejectDuplicateProducts() {

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId(1);

        OrderItemRequest item1 = new OrderItemRequest();
        item1.setProductId(1);
        item1.setQuantity(2);

        OrderItemRequest item2 = new OrderItemRequest();
        item2.setProductId(1);
        item2.setQuantity(3);

        request.setItems(List.of(item1, item2));

        Customer customer = new Customer();
        customer.setId(1);

        when(customerRepo.findById(1))
                .thenReturn(Optional.of(customer));

        assertThrows(
                InvalidOrderStatusTransitionException.class,
                () -> orderService.createOrder(request)
        );

        verify(productRepo, never()).findById(anyInt());
        verify(orderRepo, never()).save(any(Order.class));
    }
}