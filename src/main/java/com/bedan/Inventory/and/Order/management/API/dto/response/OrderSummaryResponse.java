package com.bedan.Inventory.and.Order.management.API.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class OrderSummaryResponse {
    private long totalOrders;
    private long pendingOrders;
    private long confirmedOrders;
    private long completedOrders;
    private long cancelledOrders;
    private BigDecimal totalCompletedSales;
}
