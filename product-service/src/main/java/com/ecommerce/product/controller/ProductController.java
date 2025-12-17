package com.ecommerce.product.controller;

import com.ecommerce.product.model.Product;
import com.ecommerce.product.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    
    private final ProductService productService;
    
    // Constructor Injection
    public ProductController(ProductService productService) {
        this.productService = productService;
    }
    
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }
    
    @GetMapping("/category/{category}")
    public ResponseEntity<List<Product>> getProductsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(productService.getProductsByCategory(category));
    }
    
    @GetMapping("/stats/count-by-category")
    public ResponseEntity<Map<String, Long>> getProductCountByCategory() {
        return ResponseEntity.ok(productService.getProductCountByCategory());
    }
    
    @GetMapping("/stats/avg-price-by-category")
    public ResponseEntity<Map<String, Double>> getAveragePriceByCategory() {
        return ResponseEntity.ok(productService.getAveragePriceByCategory());
    }
    
    @GetMapping("/price-range")
    public ResponseEntity<List<Product>> getProductsInPriceRange(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice) {
        return ResponseEntity.ok(productService.getProductsInPriceRange(minPrice, maxPrice));
    }
    
    @GetMapping("/in-stock-by-category")
    public ResponseEntity<Map<String, List<Product>>> getInStockProductsByCategory() {
        return ResponseEntity.ok(productService.getInStockProductsByCategory());
    }
    
    @GetMapping("/stats/total-inventory-value")
    public ResponseEntity<BigDecimal> getTotalInventoryValue() {
        return ResponseEntity.ok(productService.getTotalInventoryValue());
    }
    
    @GetMapping("/available")
    public ResponseEntity<List<Product>> getAvailableProducts() {
        return ResponseEntity.ok(productService.getAvailableProducts());
    }
    
    @GetMapping("/top-selling")
    public ResponseEntity<List<Product>> getTopSellingProducts(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(productService.getTopSellingProducts(limit));
    }
    
    @GetMapping("/low-stock")
    public ResponseEntity<List<Product>> getLowStockProducts(
            @RequestParam(defaultValue = "20") int threshold) {
        return ResponseEntity.ok(productService.getLowStockProducts(threshold));
    }
}