package com.ecommerce.product.service;

import com.ecommerce.product.model.Product;
import com.ecommerce.product.repository.ProductRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProductService {
    
    private final ProductRepository productRepository;
    
    // Constructor Injection - Dependency Inversion Principle (Spring IoC)
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    
    public Product getProductById(Long id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }
    
    // Java Stream: Filter dan collect
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findAll().stream()
            .filter(p -> p.getCategory().equalsIgnoreCase(category))
            .collect(Collectors.toList());
    }
    
    // Java Stream: Grouping dan counting
    public Map<String, Long> getProductCountByCategory() {
        return productRepository.findAll().stream()
            .collect(Collectors.groupingBy(
                Product::getCategory,
                Collectors.counting()
            ));
    }
    
    // Java Stream: Calculate average price per category
    public Map<String, Double> getAveragePriceByCategory() {
        return productRepository.findAll().stream()
            .collect(Collectors.groupingBy(
                Product::getCategory,
                Collectors.averagingDouble(p -> p.getPrice().doubleValue())
            ));
    }
    
    // Java Stream: Filter products in price range dengan sorting
    public List<Product> getProductsInPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return productRepository.findAll().stream()
            .filter(p -> p.getPrice().compareTo(minPrice) >= 0)
            .filter(p -> p.getPrice().compareTo(maxPrice) <= 0)
            .sorted((p1, p2) -> p1.getPrice().compareTo(p2.getPrice()))
            .collect(Collectors.toList());
    }
    
    // Java Stream: Filter in-stock products dan group by category
    public Map<String, List<Product>> getInStockProductsByCategory() {
        return productRepository.findAll().stream()
            .filter(p -> p.getStock() > 0)
            .collect(Collectors.groupingBy(Product::getCategory));
    }
    
    // Java Stream: Calculate total inventory value
    public BigDecimal getTotalInventoryValue() {
        return productRepository.findAll().stream()
            .map(p -> p.getPrice().multiply(BigDecimal.valueOf(p.getStock())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    public List<Product> getAvailableProducts() {
        return productRepository.findAvailableProducts();
    }
    
    public List<Product> getTopSellingProducts(int limit) {
        return productRepository.findTopSellingProducts(limit);
    }
    
    public List<Product> getLowStockProducts(int threshold) {
        return productRepository.findLowStockProducts(threshold);
    }
}