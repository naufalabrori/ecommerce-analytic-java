package com.ecommerce.analytics.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerInsight {
    private String customerName;
    private Integer orderCount;
    private BigDecimal totalSpent;
    private BigDecimal avgOrderValue;
    private LocalDateTime lastOrderDate;
    private Integer completedOrders;
}