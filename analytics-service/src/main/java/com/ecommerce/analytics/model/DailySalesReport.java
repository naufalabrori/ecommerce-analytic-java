package com.ecommerce.analytics.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DailySalesReport {
    private LocalDate saleDate;
    private Integer orderCount;
    private BigDecimal revenue;
    private BigDecimal avgOrderValue;
    private BigDecimal growthRate;
    private BigDecimal movingAvg7Days;
}