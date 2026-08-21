package com.bedan.Inventory.and.Order.management.API.service;

import com.bedan.Inventory.and.Order.management.API.dto.request.CreateProductRequest;
import com.bedan.Inventory.and.Order.management.API.dto.request.StockAdjustmentRequest;
import com.bedan.Inventory.and.Order.management.API.dto.request.StockOperation;
import com.bedan.Inventory.and.Order.management.API.dto.request.UpdateProductRequest;
import com.bedan.Inventory.and.Order.management.API.dto.response.ProductResponse;
import com.bedan.Inventory.and.Order.management.API.exception.DuplicateResourceException;
import com.bedan.Inventory.and.Order.management.API.exception.InsufficientStockException;
import com.bedan.Inventory.and.Order.management.API.exception.ResourceNotFoundException;
import com.bedan.Inventory.and.Order.management.API.mapper.ProductMapper;
import com.bedan.Inventory.and.Order.management.API.model.Product;
import com.bedan.Inventory.and.Order.management.API.repo.ProductRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {
    @Mock
    private ProductRepo productRepo;
    @Mock
    private ProductMapper productMapper;
    @InjectMocks
    private ProductService productService;

    @Test
    void addProduct(){
        CreateProductRequest request = new CreateProductRequest();
        request.setSku("SKU001");

        Product product = new Product();
        Product savedProduct = new Product();
        ProductResponse response = new ProductResponse();

        when(productRepo.existsBySku("SKU001")).thenReturn(false);
        when(productMapper.toEntity(request)).thenReturn(product);
        when(productRepo.save(product)).thenReturn(savedProduct);
        when(productMapper.toResponse(savedProduct)).thenReturn(response);

        ProductResponse result = productService.addProduct(request);
        assertNotNull(result);
        assertEquals(response,result);

        verify(productRepo).existsBySku("SKU001");
        verify(productMapper).toEntity(request);
        verify(productRepo).save(product);
        verify(productMapper).toResponse(savedProduct);
    }

    @Test
    void addProduct_shouldThrowException_whenSkuAlreadyExists() {

        CreateProductRequest request = new CreateProductRequest();
        request.setSku("SKU001");

        when(productRepo.existsBySku("SKU001")).thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> productService.addProduct(request)
        );

        verify(productRepo).existsBySku("SKU001");
        verify(productRepo, never()).save(any(Product.class));
    }
    @Test
    void getProductById_shouldReturnProduct_whenProductExists() {
        Integer id = 1;
        Product product = new Product();
        ProductResponse response = new ProductResponse();
        when(productRepo.findById(id)).thenReturn(Optional.of(product));
        when(productMapper.toResponse(product)).thenReturn(response);

        ProductResponse result = productService.getProductById(id);

        assertEquals(response, result);

        verify(productRepo).findById(id);
        verify(productMapper).toResponse(product);
    }
    @Test
    void getProductById_shouldThrowException_whenProductDoesNotExist(){
        Integer id = 1;

        when(productRepo.findById(id)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.getProductById(id)
        );

        verify(productRepo).findById(id);
        verify(productMapper, never()).toResponse(any(Product.class));
    }

    @Test
    void adjustStock_shouldIncreaseStock_whenOperationIsAdd() {

        Integer id = 1;

        Product product = new Product();
        product.setQuantityInStock(10);

        StockAdjustmentRequest request = new StockAdjustmentRequest();
        request.setOperation(StockOperation.ADD);
        request.setQuantity(5);

        ProductResponse response = new ProductResponse();

        when(productRepo.findById(id)).thenReturn(Optional.of(product));
        when(productRepo.save(product)).thenReturn(product);
        when(productMapper.toResponse(product)).thenReturn(response);

        productService.adjustStock(id, request);

        assertEquals(15, product.getQuantityInStock());

        verify(productRepo).save(product);
    }

    @Test
    void adjustStock_shouldDecreaseStock_whenOperationIsSubtract() {

        Integer id = 1;

        Product product = new Product();
        product.setQuantityInStock(10);

        StockAdjustmentRequest request = new StockAdjustmentRequest();
        request.setOperation(StockOperation.SUBTRACT);
        request.setQuantity(4);

        ProductResponse response = new ProductResponse();

        when(productRepo.findById(id)).thenReturn(Optional.of(product));
        when(productRepo.save(product)).thenReturn(product);
        when(productMapper.toResponse(product)).thenReturn(response);

        productService.adjustStock(id, request);

        assertEquals(6, product.getQuantityInStock());

        verify(productRepo).save(product);
    }

    @Test
    void adjustStock_shouldThrowException_whenStockIsInsufficient() {

        Integer id = 1;

        Product product = new Product();
        product.setSku("SKU001");
        product.setQuantityInStock(5);

        StockAdjustmentRequest request = new StockAdjustmentRequest();
        request.setOperation(StockOperation.SUBTRACT);
        request.setQuantity(10);

        when(productRepo.findById(id)).thenReturn(Optional.of(product));

        assertThrows(
                InsufficientStockException.class,
                () -> productService.adjustStock(id, request)
        );

        verify(productRepo, never()).save(any(Product.class));

        assertEquals(5, product.getQuantityInStock());
    }

    @Test
    void deactivateProduct_shouldSetProductInactive() {

        Integer id = 1;

        Product product = new Product();
        product.setActive(true);

        when(productRepo.findById(id)).thenReturn(Optional.of(product));

        productService.deactivateProduct(id);

        assertFalse(product.isActive());

        verify(productRepo).save(product);
    }

    @Test
    void deactivateProduct_shouldThrowException_whenProductDoesNotExist() {

        Integer id = 1;

        when(productRepo.findById(id)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.deactivateProduct(id)
        );

        verify(productRepo, never()).save(any(Product.class));
    }

    @Test
    void getAllProducts_shouldReturnAllProducts() {

        Product product1 = new Product();
        product1.setId(1);
        product1.setName("Product 1");
        product1.setSku("SKU001");

        Product product2 = new Product();
        product2.setId(2);
        product2.setName("Product 2");
        product2.setSku("SKU002");

        ProductResponse response1 = new ProductResponse();
        response1.setId(1);
        response1.setName("Product 1");
        response1.setSku("SKU001");

        ProductResponse response2 = new ProductResponse();
        response2.setId(2);
        response2.setName("Product 2");
        response2.setSku("SKU002");

        when(productRepo.findAll()).thenReturn(List.of(product1, product2));

        when(productMapper.toResponse(product1)).thenReturn(response1);
        when(productMapper.toResponse(product2)).thenReturn(response2);

        List<ProductResponse> result = productService.getAllProducts();

        assertEquals(2, result.size());

        assertEquals(1, result.get(0).getId());
        assertEquals("Product 1", result.get(0).getName());
        assertEquals("SKU001", result.get(0).getSku());

        assertEquals(2, result.get(1).getId());
        assertEquals("Product 2", result.get(1).getName());
        assertEquals("SKU002", result.get(1).getSku());

        verify(productRepo).findAll();
        verify(productMapper).toResponse(product1);
        verify(productMapper).toResponse(product2);
    }

    @Test
    void updateProduct_shouldUpdateProductSuccessfully() {

        Integer id = 1;

        Product product = new Product();
        product.setSku("OLD-SKU");

        UpdateProductRequest request = new UpdateProductRequest();
        request.setSku("NEW-SKU");

        ProductResponse response = new ProductResponse();

        when(productRepo.findById(id)).thenReturn(Optional.of(product));
        when(productRepo.existsBySku("NEW-SKU")).thenReturn(false);
        when(productRepo.save(product)).thenReturn(product);
        when(productMapper.toResponse(product)).thenReturn(response);

        ProductResponse result = productService.updateProduct(id, request);

        assertEquals(response, result);

        verify(productRepo).findById(id);
        verify(productRepo).existsBySku("NEW-SKU");
        verify(productMapper).updateEntity(product, request);
        verify(productRepo).save(product);
        verify(productMapper).toResponse(product);
    }

    @Test
    void updateProduct_shouldThrowException_whenProductDoesNotExist() {

        Integer id = 1;

        UpdateProductRequest request = new UpdateProductRequest();
        request.setSku("NEW-SKU");

        when(productRepo.findById(id)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.updateProduct(id, request)
        );

        verify(productRepo).findById(id);
        verify(productRepo, never()).save(any(Product.class));
    }

    @Test
    void updateProduct_shouldThrowException_whenNewSkuAlreadyExists() {

        Integer id = 1;

        Product product = new Product();
        product.setSku("OLD-SKU");

        UpdateProductRequest request = new UpdateProductRequest();
        request.setSku("EXISTING-SKU");

        when(productRepo.findById(id)).thenReturn(Optional.of(product));
        when(productRepo.existsBySku("EXISTING-SKU")).thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> productService.updateProduct(id, request)
        );

        verify(productRepo).findById(id);
        verify(productRepo).existsBySku("EXISTING-SKU");
        verify(productRepo, never()).save(any(Product.class));
        verify(productMapper, never()).updateEntity(any(Product.class), any(UpdateProductRequest.class));
    }
}
