package com.ecommerce.order.controller;

import com.ecommerce.order.model.Order;
import com.ecommerce.order.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    
    private final OrderService orderService;
    
    // Constructor Injection
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    
    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }
    
    @GetMapping("/grouped-by-status")
    public ResponseEntity<Map<String, List<Order>>> groupOrdersByStatus() {
        return ResponseEntity.ok(orderService.groupOrdersByStatus());
    }
    
    @GetMapping("/stats/total-revenue")
    public ResponseEntity<BigDecimal> calculateTotalRevenue() {
        return ResponseEntity.ok(orderService.calculateTotalRevenue());
    }
    
    @GetMapping("/above-amount")
    public ResponseEntity<List<Order>> getOrdersAboveAmount(
            @RequestParam BigDecimal minAmount) {
        return ResponseEntity.ok(orderService.getOrdersAboveAmount(minAmount));
    }
    
    @GetMapping("/stats/count-by-customer")
    public ResponseEntity<Map<String, Long>> countOrdersByCustomer() {
        return ResponseEntity.ok(orderService.countOrdersByCustomer());
    }
    
    @GetMapping("/high-value-items")
    public ResponseEntity<List<Order>> getOrdersWithHighValueItems(
            @RequestParam BigDecimal minItemPrice) {
        return ResponseEntity.ok(orderService.getOrdersWithHighValueItems(minItemPrice));
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Order>> getOrdersByStatus(@PathVariable String status) {
        return ResponseEntity.ok(orderService.getOrdersByStatus(status));
    }
}