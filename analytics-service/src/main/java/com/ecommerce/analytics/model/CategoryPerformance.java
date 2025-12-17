package com.ecommerce.analytics.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryPerformance {
    private String category;
    private Integer totalOrders;
    private Integer totalQuantitySold;
    private BigDecimal totalRevenue;
    private BigDecimal avgProductPrice;
    private Integer totalProducts;
    private Integer revenueRank;
}