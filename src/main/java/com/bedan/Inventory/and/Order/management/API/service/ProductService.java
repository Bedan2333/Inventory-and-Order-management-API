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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepo productRepo;
    private final ProductMapper productMapper;

    public ProductResponse addProduct(CreateProductRequest request) {
        if (productRepo.existsBySku(request.getSku())) {
            throw new DuplicateResourceException(
                    "A product with SKU '" + request.getSku() + "' already exists");
        }

        Product product = productMapper.toEntity(request);
        Product savedProduct = productRepo.save(product);
        return productMapper.toResponse(savedProduct);
    }

    public List<ProductResponse> getAllProducts() {
        return getAllProducts(null, null);
    }

    public List<ProductResponse> getAllProducts(Boolean active, String name) {
        if (active != null && name != null) {
            return productRepo.findByActiveAndNameContainingIgnoreCase(active, name)
                    .stream().map(productMapper::toResponse).toList();
        } else if (active != null) {
            return productRepo.findByActive(active)
                    .stream().map(productMapper::toResponse).toList();
        } else if (name != null) {
            return productRepo.findByNameContainingIgnoreCase(name)
                    .stream().map(productMapper::toResponse).toList();
        }
        return productRepo.findAll()
                .stream()
                .map(productMapper::toResponse)
                .toList();
    }

    public ProductResponse getProductById(Integer id) {
        Product product = productRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + id));
        return productMapper.toResponse(product);
    }

    public ProductResponse updateProduct(Integer id, UpdateProductRequest request) {
        Product product = productRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + id));

        if (!product.getSku().equals(request.getSku()) &&
                productRepo.existsBySku(request.getSku())) {
            throw new DuplicateResourceException(
                    "A product with SKU '" + request.getSku() + "' already exists");
        }

        productMapper.updateEntity(product, request);
        return productMapper.toResponse(productRepo.save(product));
    }

    @org.springframework.transaction.annotation.Transactional
    public ProductResponse adjustStock(Integer id, StockAdjustmentRequest request) {
        Product product = productRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + id));

        if (request.getOperation() == StockOperation.ADD) {
            product.setQuantityInStock(product.getQuantityInStock() + request.getQuantity());
        } else if (request.getOperation() == StockOperation.SUBTRACT) {
            int newStock = product.getQuantityInStock() - request.getQuantity();
            if (newStock < 0) {
                throw new InsufficientStockException(
                        "Insufficient stock for product " + product.getSku());
            }
            product.setQuantityInStock(newStock);
        }

        Product updatedProduct = productRepo.save(product);
        return productMapper.toResponse(updatedProduct);
    }

    @org.springframework.transaction.annotation.Transactional
    public void deactivateProduct(Integer id) {
        Product product = productRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + id));
        product.setActive(false);
        productRepo.save(product);
    }
}