package com.ecommerce.analytics.controller;

import com.ecommerce.analytics.model.*;
import com.ecommerce.analytics.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {
    
    private final AnalyticsService analyticsService;
    
    // Constructor Injection
    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }
    
    @GetMapping("/daily-sales")
    public ResponseEntity<List<DailySalesReport>> getDailySalesReport() {
        return ResponseEntity.ok(analyticsService.getDailySalesReport());
    }
    
    @GetMapping("/high-growth-days")
    public ResponseEntity<List<DailySalesReport>> getHighGrowthDays() {
        return ResponseEntity.ok(analyticsService.getHighGrowthDays());
    }
    
    @GetMapping("/avg-daily-revenue")
    public ResponseEntity<BigDecimal> getAverageDailyRevenue() {
        return ResponseEntity.ok(analyticsService.getAverageDailyRevenue());
    }
    
    @GetMapping("/category-performance")
    public ResponseEntity<List<CategoryPerformance>> getCategoryPerformance() {
        return ResponseEntity.ok(analyticsService.getCategoryPerformance());
    }
    
    @GetMapping("/total-revenue")
    public ResponseEntity<BigDecimal> getTotalRevenue() {
        return ResponseEntity.ok(analyticsService.getTotalRevenue());
    }
    
    @GetMapping("/top-categories")
    public ResponseEntity<List<CategoryPerformance>> getTopCategories(
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(analyticsService.getTopCategories(limit));
    }
    
    @GetMapping("/categories-above-revenue")
    public ResponseEntity<List<CategoryPerformance>> getCategoriesAboveRevenue(
            @RequestParam BigDecimal minRevenue) {
        return ResponseEntity.ok(analyticsService.getCategoriesAboveRevenue(minRevenue));
    }
    
    @GetMapping("/top-customers")
    public ResponseEntity<List<CustomerInsight>> getTopCustomers(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(analyticsService.getTopCustomers(limit));
    }
    
    @GetMapping("/customer-segmentation")
    public ResponseEntity<CustomerSegmentation> getCustomerSegmentation() {
        return ResponseEntity.ok(analyticsService.segmentCustomers());
    }
    
    @GetMapping("/avg-customer-lifetime-value")
    public ResponseEntity<Double> getAverageCustomerLifetimeValue() {
        return ResponseEntity.ok(analyticsService.getAverageCustomerLifetimeValue());
    }
}