package com.bedan.Inventory.and.Order.management.API;

import com.bedan.Inventory.and.Order.management.API.model.Customer;
import com.bedan.Inventory.and.Order.management.API.model.Order;
import com.bedan.Inventory.and.Order.management.API.model.OrderStatus;
import com.bedan.Inventory.and.Order.management.API.model.Product;
import com.bedan.Inventory.and.Order.management.API.repo.CustomerRepo;
import com.bedan.Inventory.and.Order.management.API.repo.OrderRepo;
import com.bedan.Inventory.and.Order.management.API.repo.ProductRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class OrderIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepo productRepo;

    @Autowired
    private CustomerRepo customerRepo;

    @Autowired
    private OrderRepo orderRepo;

    @BeforeEach
    void setup() {
        orderRepo.deleteAll();
        productRepo.deleteAll();
        customerRepo.deleteAll();
    }

    @Test
    void createProduct_shouldReturn201AndSaveProduct() throws Exception {

        String request = """
                {
                    "name": "Test Product",
                    "sku": "TEST-123",
                    "description": "This is a test product",
                    "price": 100.00,
                    "quantityInStock": 100
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Test Product")))
                .andExpect(jsonPath("$.sku", is("TEST-123")))
                .andExpect(jsonPath("$.quantityInStock", is(100)));

        Product savedProduct = productRepo.findAll()
                .stream()
                .findFirst()
                .orElseThrow();

        assertEquals("Test Product", savedProduct.getName());
        assertEquals("TEST-123", savedProduct.getSku());
        assertEquals(100, savedProduct.getQuantityInStock());
    }

    @Test
    void createCustomer_shouldReturn201AndSaveCustomer() throws Exception {

        String request = """
                {
                    "name": "Jane Doe",
                    "email": "jane@example.com",
                    "phoneNumber": "0712345678"
                }
                """;

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Jane Doe")))
                .andExpect(jsonPath("$.email", is("jane@example.com")))
                .andExpect(jsonPath("$.phoneNumber", is("0712345678")));

        Customer savedCustomer = customerRepo.findAll()
                .stream()
                .findFirst()
                .orElseThrow();

        assertEquals("Jane Doe", savedCustomer.getName());
        assertEquals("jane@example.com", savedCustomer.getEmail());
        assertEquals("0712345678", savedCustomer.getPhoneNumber());
    }

    @Test
    @Transactional
    void createOrder_shouldReturn201AndReduceStock() throws Exception {

        Customer customer = createCustomer();

        Product product = createProduct(
                "Wireless Keyboard",
                "KEYBOARD-001",
                new BigDecimal("3500.00"),
                10,
                true
        );

        String request = """
            {
                "customerId": %d,
                "items": [
                    {
                        "productId": %d,
                        "quantity": 2
                    }
                ]
            }
            """.formatted(customer.getId(), product.getId());

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("PENDING")))
                .andExpect(jsonPath("$.totalAmount", is(7000.0)));

        Product updatedProduct = productRepo.findById(product.getId())
                .orElseThrow();

        assertEquals(8, updatedProduct.getQuantityInStock());

        Order savedOrder = orderRepo.findAll()
                .stream()
                .findFirst()
                .orElseThrow();

        assertEquals(OrderStatus.PENDING, savedOrder.getStatus());
        assertEquals(new BigDecimal("7000.00"), savedOrder.getTotalAmount());
        assertEquals(1, savedOrder.getItems().size());

        assertEquals(
                new BigDecimal("3500.00"),
                savedOrder.getItems().get(0).getUnitPrice()
        );

        assertEquals(
                new BigDecimal("7000.00"),
                savedOrder.getItems().get(0).getSubtotal()
        );
    }

    @Test
    void createOrder_shouldRejectInsufficientStock() throws Exception {

        Customer customer = createCustomer();

        Product product = createProduct(
                "Mouse",
                "MOUSE-001",
                new BigDecimal("1500.00"),
                5,
                true
        );

        String request = """
                {
                    "customerId": %d,
                    "items": [
                        {
                            "productId": %d,
                            "quantity": 10
                        }
                    ]
                }
                """.formatted(customer.getId(), product.getId());

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.error", is("Conflict")));

        Product unchangedProduct = productRepo.findById(product.getId())
                .orElseThrow();

        assertEquals(5, unchangedProduct.getQuantityInStock());

        assertTrue(orderRepo.findAll().isEmpty());
    }

    @Test
    void confirmOrder_shouldRejectInvalidStatusTransition() throws Exception {

        Customer customer = createCustomer();

        Product product = createProduct(
                "Monitor",
                "MONITOR-001",
                new BigDecimal("15000.00"),
                5,
                true
        );

        Order order = createOrderDirectly(customer, product);

        order.setStatus(OrderStatus.COMPLETED);
        orderRepo.save(order);

        mockMvc.perform(patch("/api/orders/{id}/confirm", order.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.error", is("Conflict")));

        Order unchangedOrder = orderRepo.findById(order.getId())
                .orElseThrow();

        assertEquals(OrderStatus.COMPLETED, unchangedOrder.getStatus());
    }

    @Test
    void cancelOrder_shouldRestoreStock() throws Exception {

        Customer customer = createCustomer();

        Product product = createProduct(
                "Keyboard",
                "KEYBOARD-002",
                new BigDecimal("3500.00"),
                10,
                true
        );

        String request = """
                {
                    "customerId": %d,
                    "items": [
                        {
                            "productId": %d,
                            "quantity": 3
                        }
                    ]
                }
                """.formatted(customer.getId(), product.getId());

        String response = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Integer orderId = orderRepo.findAll()
                .stream()
                .findFirst()
                .map(Order::getId)
                .orElseThrow();

        Product reducedProduct = productRepo.findById(product.getId())
                .orElseThrow();

        assertEquals(7, reducedProduct.getQuantityInStock());

        mockMvc.perform(patch("/api/orders/{id}/cancel", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CANCELLED")));

        Product restoredProduct = productRepo.findById(product.getId())
                .orElseThrow();

        assertEquals(10, restoredProduct.getQuantityInStock());

        Order cancelledOrder = orderRepo.findById(orderId)
                .orElseThrow();

        assertEquals(OrderStatus.CANCELLED, cancelledOrder.getStatus());
    }

    @Test
    void createOrder_shouldRollbackWhenOneItemIsInvalid() throws Exception {

        Customer customer = createCustomer();

        Product validProduct = createProduct(
                "Keyboard",
                "KEYBOARD-003",
                new BigDecimal("3500.00"),
                10,
                true
        );

        Product secondProduct = createProduct(
                "Mouse",
                "MOUSE-003",
                new BigDecimal("1500.00"),
                5,
                true
        );

        String request = """
                {
                    "customerId": %d,
                    "items": [
                        {
                            "productId": %d,
                            "quantity": 2
                        },
                        {
                            "productId": 99999,
                            "quantity": 1
                        }
                    ]
                }
                """.formatted(customer.getId(), validProduct.getId());

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));

        Product unchangedValidProduct = productRepo
                .findById(validProduct.getId())
                .orElseThrow();

        Product unchangedSecondProduct = productRepo
                .findById(secondProduct.getId())
                .orElseThrow();

        assertEquals(10, unchangedValidProduct.getQuantityInStock());
        assertEquals(5, unchangedSecondProduct.getQuantityInStock());

        assertTrue(orderRepo.findAll().isEmpty());
    }

    private Customer createCustomer() {

        Customer customer = new Customer();
        customer.setName("Test Customer");
        customer.setEmail("customer" + System.nanoTime() + "@example.com");
        customer.setPhoneNumber("0712345678");

        return customerRepo.save(customer);
    }

    private Product createProduct(
            String name,
            String sku,
            BigDecimal price,
            int quantity,
            boolean active) {

        Product product = new Product();
        product.setName(name);
        product.setSku(sku);
        product.setPrice(price);
        product.setQuantityInStock(quantity);
        product.setActive(active);

        return productRepo.save(product);
    }

    private Order createOrderDirectly(
            Customer customer,
            Product product) {

        Order order = new Order();
        order.setOrderNumber("TEST-" + System.nanoTime());
        order.setCustomer(customer);
        order.setStatus(OrderStatus.PENDING);
        order.setTotalAmount(BigDecimal.ZERO);

        return orderRepo.save(order);
    }
}