package com.bedan.Inventory.and.Order.management.API.controller;

import com.bedan.Inventory.and.Order.management.API.dto.response.LowStockProductResponse;
import com.bedan.Inventory.and.Order.management.API.dto.response.OrderSummaryResponse;
import com.bedan.Inventory.and.Order.management.API.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/orders/summary")
    public ResponseEntity<OrderSummaryResponse> getOrderSummary() {

        return ResponseEntity.ok(
                reportService.getOrderBySummary()
        );
    }

    @GetMapping("/products/low-stock")
    public ResponseEntity<List<LowStockProductResponse>> getLowStockProducts(
            @RequestParam Integer threshold) {

        return ResponseEntity.ok(
                reportService.getLowStockProducts(threshold)
        );
    }
}