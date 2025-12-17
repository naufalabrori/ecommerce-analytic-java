package com.ecommerce.analytics.repository;

import com.ecommerce.analytics.model.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class AnalyticsRepository {
    
    private final JdbcTemplate jdbcTemplate;
    
    // Constructor Injection - Spring IoC
    public AnalyticsRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    
    // Intermediate SQL: CTE (Common Table Expression) + Window Functions
    public List<DailySalesReport> getDailySalesReport() {
        String sql = """
            WITH daily_sales AS (
                SELECT 
                    DATE(order_date) as sale_date,
                    COUNT(*) as order_count,
                    SUM(total_amount) as revenue,
                    AVG(total_amount) as avg_order_value
                FROM orders
                WHERE status = 'COMPLETED'
                GROUP BY DATE(order_date)
            ),
            sales_with_trend AS (
                SELECT 
                    sale_date,
                    order_count,
                    revenue,
                    avg_order_value,
                    LAG(revenue) OVER (ORDER BY sale_date) as prev_day_revenue,
                    AVG(revenue) OVER (
                        ORDER BY sale_date 
                        ROWS BETWEEN 6 PRECEDING AND CURRENT ROW
                    ) as moving_avg_7days
                FROM daily_sales
            )
            SELECT 
                sale_date,
                order_count,
                revenue,
                avg_order_value,
                CASE 
                    WHEN prev_day_revenue IS NOT NULL AND prev_day_revenue > 0
                    THEN ((revenue - prev_day_revenue) / prev_day_revenue * 100)
                    ELSE 0 
                END as growth_rate,
                moving_avg_7days
            FROM sales_with_trend
            ORDER BY sale_date DESC
            """;
        
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            DailySalesReport report = new DailySalesReport();
            report.setSaleDate(rs.getDate("sale_date").toLocalDate());
            report.setOrderCount(rs.getInt("order_count"));
            report.setRevenue(rs.getBigDecimal("revenue"));
            report.setAvgOrderValue(rs.getBigDecimal("avg_order_value"));
            report.setGrowthRate(rs.getBigDecimal("growth_rate"));
            report.setMovingAvg7Days(rs.getBigDecimal("moving_avg_7days"));
            return report;
        });
    }
    
    // Intermediate SQL: Multiple JOINs + Window Function (RANK)
    public List<CategoryPerformance> getCategoryPerformance() {
        String sql = """
            SELECT 
                p.category,
                COUNT(DISTINCT o.id) as total_orders,
                COALESCE(SUM(oi.quantity), 0) as total_quantity_sold,
                COALESCE(SUM(oi.quantity * oi.price), 0) as total_revenue,
                AVG(p.price) as avg_product_price,
                (SELECT COUNT(*) FROM products WHERE category = p.category) as total_products,
                RANK() OVER (ORDER BY COALESCE(SUM(oi.quantity * oi.price), 0) DESC) as revenue_rank
            FROM products p
            LEFT JOIN order_items oi ON p.id = oi.product_id
            LEFT JOIN orders o ON oi.order_id = o.id AND o.status = 'COMPLETED'
            GROUP BY p.category
            ORDER BY total_revenue DESC
            """;
        
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            CategoryPerformance cp = new CategoryPerformance();
            cp.setCategory(rs.getString("category"));
            cp.setTotalOrders(rs.getInt("total_orders"));
            cp.setTotalQuantitySold(rs.getInt("total_quantity_sold"));
            cp.setTotalRevenue(rs.getBigDecimal("total_revenue"));
            cp.setAvgProductPrice(rs.getBigDecimal("avg_product_price"));
            cp.setTotalProducts(rs.getInt("total_products"));
            cp.setRevenueRank(rs.getInt("revenue_rank"));
            return cp;
        });
    }
    
    // Intermediate SQL: Correlated Subquery
    public List<CustomerInsight> getTopCustomers(int limit) {
        String sql = """
            SELECT 
                customer_name,
                COUNT(*) as order_count,
                SUM(total_amount) as total_spent,
                AVG(total_amount) as avg_order_value,
                MAX(order_date) as last_order_date,
                (
                    SELECT COUNT(*) 
                    FROM orders o2 
                    WHERE o2.customer_name = o.customer_name 
                    AND o2.status = 'COMPLETED'
                ) as completed_orders
            FROM orders o
            GROUP BY customer_name
            ORDER BY total_spent DESC
            LIMIT ?
            """;
        
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            CustomerInsight ci = new CustomerInsight();
            ci.setCustomerName(rs.getString("customer_name"));
            ci.setOrderCount(rs.getInt("order_count"));
            ci.setTotalSpent(rs.getBigDecimal("total_spent"));
            ci.setAvgOrderValue(rs.getBigDecimal("avg_order_value"));
            ci.setLastOrderDate(rs.getTimestamp("last_order_date").toLocalDateTime());
            ci.setCompletedOrders(rs.getInt("completed_orders"));
            return ci;
        });
    }
    
    // Intermediate SQL: Subquery in SELECT + aggregate
    public List<Object[]> getProductSalesComparison() {
        String sql = """
            SELECT 
                p.id,
                p.name,
                p.category,
                COALESCE(SUM(oi.quantity), 0) as total_sold,
                (
                    SELECT AVG(quantity) 
                    FROM order_items oi2 
                    JOIN products p2 ON oi2.product_id = p2.id 
                    WHERE p2.category = p.category
                ) as category_avg_sales
            FROM products p
            LEFT JOIN order_items oi ON p.id = oi.product_id
            GROUP BY p.id, p.name, p.category
            HAVING SUM(oi.quantity) > 0
            ORDER BY total_sold DESC
            """;
        
        return jdbcTemplate.query(sql, (rs, rowNum) -> new Object[]{
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("category"),
            rs.getInt("total_sold"),
            rs.getBigDecimal("category_avg_sales")
        });
    }
}