package com.ecommerce.order.service;

import com.ecommerce.order.model.Order;
import com.ecommerce.order.model.OrderItem;
import com.ecommerce.order.repository.OrderRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderService {
    
    private final OrderRepository orderRepository;
    
    // Constructor Injection - Spring IoC
    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }
    
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
    
    public Order getOrderById(Long id) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
        
        // Load order items
        List<OrderItem> items = orderRepository.findOrderItemsByOrderId(id);
        order.setItems(items);
        
        return order;
    }
    
    // Java Stream: Group orders by status
    public Map<String, List<Order>> groupOrdersByStatus() {
        return orderRepository.findAll().stream()
            .collect(Collectors.groupingBy(Order::getStatus));
    }
    
    // Java Stream: Calculate total revenue
    public BigDecimal calculateTotalRevenue() {
        return orderRepository.findAll().stream()
            .filter(o -> "COMPLETED".equals(o.getStatus()))
            .map(Order::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    // Java Stream: Get orders above certain amount
    public List<Order> getOrdersAboveAmount(BigDecimal minAmount) {
        return orderRepository.findAll().stream()
            .filter(o -> o.getTotalAmount().compareTo(minAmount) >= 0)
            .sorted((o1, o2) -> o2.getTotalAmount().compareTo(o1.getTotalAmount()))
            .collect(Collectors.toList());
    }
    
    // Java Stream: Count orders by customer
    public Map<String, Long> countOrdersByCustomer() {
        return orderRepository.findAll().stream()
            .collect(Collectors.groupingBy(
                Order::getCustomerName,
                Collectors.counting()
            ));
    }
    
    public List<Order> getOrdersWithHighValueItems(BigDecimal minItemPrice) {
        return orderRepository.findOrdersWithHighValueItems(minItemPrice);
    }
    
    public List<Order> getOrdersByStatus(String status) {
        return orderRepository.findOrdersByStatus(status);
    }
}