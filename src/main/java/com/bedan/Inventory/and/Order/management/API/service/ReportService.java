package com.bedan.Inventory.and.Order.management.API.service;

import com.bedan.Inventory.and.Order.management.API.dto.response.LowStockProductResponse;
import com.bedan.Inventory.and.Order.management.API.dto.response.OrderSummaryResponse;
import com.bedan.Inventory.and.Order.management.API.model.Order;
import com.bedan.Inventory.and.Order.management.API.model.OrderStatus;
import com.bedan.Inventory.and.Order.management.API.model.Product;
import com.bedan.Inventory.and.Order.management.API.repo.OrderRepo;
import com.bedan.Inventory.and.Order.management.API.repo.ProductRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {
    private final OrderRepo orderRepo;
    private final ProductRepo productRepo;

    public OrderSummaryResponse getOrderBySummary(){
        long totalOrders = orderRepo.count();
        long pendingOrders = orderRepo.countByStatus(OrderStatus.PENDING);
        long confirmedOrders = orderRepo.countByStatus(OrderStatus.CONFIRMED);
        long completedOrders = orderRepo.countByStatus(OrderStatus.COMPLETED);
        long cancelledOrders = orderRepo.countByStatus(OrderStatus.CANCELLED);

        BigDecimal totalCompletedSales = orderRepo.findByStatus(OrderStatus.COMPLETED)
                .stream()
                .map(Order::getTotalAmount)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
        return OrderSummaryResponse.builder()
                .totalOrders(totalOrders)
                .pendingOrders(pendingOrders)
                .confirmedOrders(confirmedOrders)
                .completedOrders(completedOrders)
                .cancelledOrders(cancelledOrders)
                .totalCompletedSales(totalCompletedSales)
                .build();
    }
    public List<LowStockProductResponse> getLowStockProducts(Integer threshold){
        List<Product> products=productRepo.findByActiveTrueAndQuantityInStockLessThanEqual(threshold);
        return products.stream()
                .map(product->LowStockProductResponse.builder()
                        .id(product.getId())
                        .name(product.getName())
                        .sku(product.getSku())
                        .price(product.getPrice())
                        .quantityInStock(product.getQuantityInStock())
                        .build()
                )
                .toList();
    }


}