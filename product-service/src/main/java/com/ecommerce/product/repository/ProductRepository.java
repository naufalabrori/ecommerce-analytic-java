package com.ecommerce.product.repository;

import com.ecommerce.product.model.Product;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class ProductRepository {
    
    private final JdbcTemplate jdbcTemplate;
    
    // Constructor Injection - Spring IoC/DI
    public ProductRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    
    private final RowMapper<Product> productRowMapper = (rs, rowNum) -> {
        Product product = new Product();
        product.setId(rs.getLong("id"));
        product.setName(rs.getString("name"));
        product.setCategory(rs.getString("category"));
        product.setPrice(rs.getBigDecimal("price"));
        product.setStock(rs.getInt("stock"));
        product.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return product;
    };
    
    public List<Product> findAll() {
        String sql = "SELECT * FROM products ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, productRowMapper);
    }
    
    public Optional<Product> findById(Long id) {
        String sql = "SELECT * FROM products WHERE id = ?";
        List<Product> results = jdbcTemplate.query(sql, productRowMapper, id);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }
    
    // Intermediate SQL: Subquery untuk filter products
    public List<Product> findAvailableProducts() {
        String sql = """
            SELECT * FROM products 
            WHERE stock > 0 
            AND price <= (SELECT AVG(price) * 1.5 FROM products)
            ORDER BY stock DESC
            """;
        return jdbcTemplate.query(sql, productRowMapper);
    }
    
    // Intermediate SQL: JOIN dengan aggregate function
    public List<Product> findTopSellingProducts(int limit) {
        String sql = """
            SELECT p.*, COALESCE(SUM(oi.quantity), 0) as total_sold
            FROM products p
            LEFT JOIN order_items oi ON p.id = oi.product_id
            LEFT JOIN orders o ON oi.order_id = o.id
            WHERE o.status = 'COMPLETED' OR o.status IS NULL
            GROUP BY p.id
            ORDER BY total_sold DESC
            LIMIT ?
            """;
        return jdbcTemplate.query(sql, productRowMapper, limit);
    }
    
    // Intermediate SQL: Subquery in WHERE clause
    public List<Product> findLowStockProducts(int threshold) {
        String sql = """
            SELECT * FROM products
            WHERE stock < ?
            AND id IN (
                SELECT DISTINCT product_id 
                FROM order_items 
                WHERE order_id IN (
                    SELECT id FROM orders 
                    WHERE status = 'COMPLETED'
                )
            )
            ORDER BY stock ASC
            """;
        return jdbcTemplate.query(sql, productRowMapper, threshold);
    }
}