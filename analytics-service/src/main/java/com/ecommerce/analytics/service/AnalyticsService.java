package com.ecommerce.analytics.service;

import com.ecommerce.analytics.model.*;
import com.ecommerce.analytics.repository.AnalyticsRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {
    
    private final AnalyticsRepository analyticsRepository;
    
    // Constructor Injection - Spring IoC
    public AnalyticsService(AnalyticsRepository analyticsRepository) {
        this.analyticsRepository = analyticsRepository;
    }
    
    public List<DailySalesReport> getDailySalesReport() {
        return analyticsRepository.getDailySalesReport();
    }
    
    // Java Stream: Filter days with positive growth
    public List<DailySalesReport> getHighGrowthDays() {
        return analyticsRepository.getDailySalesReport().stream()
            .filter(report -> report.getGrowthRate() != null)
            .filter(report -> report.getGrowthRate().compareTo(BigDecimal.valueOf(10)) > 0)
            .collect(Collectors.toList());
    }
    
    // Java Stream: Calculate average daily revenue
    public BigDecimal getAverageDailyRevenue() {
        List<DailySalesReport> reports = analyticsRepository.getDailySalesReport();
        if (reports.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal total = reports.stream()
            .map(DailySalesReport::getRevenue)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return total.divide(BigDecimal.valueOf(reports.size()), 2, BigDecimal.ROUND_HALF_UP);
    }
    
    public List<CategoryPerformance> getCategoryPerformance() {
        return analyticsRepository.getCategoryPerformance();
    }
    
    // Java Stream: Calculate total revenue across all categories
    public BigDecimal getTotalRevenue() {
        return analyticsRepository.getCategoryPerformance().stream()
            .map(CategoryPerformance::getTotalRevenue)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    // Java Stream: Get top performing categories
    public List<CategoryPerformance> getTopCategories(int limit) {
        return analyticsRepository.getCategoryPerformance().stream()
            .limit(limit)
            .collect(Collectors.toList());
    }
    
    // Java Stream: Filter categories by minimum revenue
    public List<CategoryPerformance> getCategoriesAboveRevenue(BigDecimal minRevenue) {
        return analyticsRepository.getCategoryPerformance().stream()
            .filter(cp -> cp.getTotalRevenue().compareTo(minRevenue) >= 0)
            .collect(Collectors.toList());
    }
    
    public List<CustomerInsight> getTopCustomers(int limit) {
        return analyticsRepository.getTopCustomers(limit);
    }
    
    // Java Stream: Customer segmentation based on spending
    public CustomerSegmentation segmentCustomers() {
        List<CustomerInsight> allCustomers = analyticsRepository.getTopCustomers(1000);
        
        // VIP: > 10 million
        List<CustomerInsight> vip = allCustomers.stream()
            .filter(c -> c.getTotalSpent().compareTo(BigDecimal.valueOf(10000000)) > 0)
            .collect(Collectors.toList());
        
        // Regular: 1-10 million
        List<CustomerInsight> regular = allCustomers.stream()
            .filter(c -> c.getTotalSpent().compareTo(BigDecimal.valueOf(10000000)) <= 0)
            .filter(c -> c.getTotalSpent().compareTo(BigDecimal.valueOf(1000000)) > 0)
            .collect(Collectors.toList());
        
        // Occasional: < 1 million
        List<CustomerInsight> occasional = allCustomers.stream()
            .filter(c -> c.getTotalSpent().compareTo(BigDecimal.valueOf(1000000)) <= 0)
            .collect(Collectors.toList());
        
        CustomerSegmentation segmentation = new CustomerSegmentation();
        segmentation.setVipCustomers(vip);
        segmentation.setRegularCustomers(regular);
        segmentation.setOccasionalCustomers(occasional);
        
        return segmentation;
    }
    
    // Java Stream: Calculate customer lifetime value statistics
    public Double getAverageCustomerLifetimeValue() {
        return analyticsRepository.getTopCustomers(1000).stream()
            .mapToDouble(c -> c.getTotalSpent().doubleValue())
            .average()
            .orElse(0.0);
    }
}