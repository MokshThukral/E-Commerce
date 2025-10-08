package com.ecommerce.dao;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.ecommerce.model.Product;

/**
 * JDBC implementation of ProductDao
 */
@Repository
public class ProductDaoImpl implements ProductDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // RowMapper for Product using lambda expression
    private final RowMapper<Product> productRowMapper = (rs, rowNum) -> {
        Product product = new Product();
        product.setProductId(rs.getLong("product_id"));
        product.setName(rs.getString("name"));
        product.setDescription(rs.getString("description"));
        product.setPrice(rs.getBigDecimal("price"));
        product.setStockQuantity(rs.getInt("stock_quantity"));
        product.setImageUrl(rs.getString("image_url"));
        product.setCategoryId(rs.getLong("category_id"));
        product.setBrand(rs.getString("brand"));
        product.setSku(rs.getString("sku"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            product.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            product.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        product.setActive(rs.getBoolean("is_active"));
        return product;
    };

    @Override
    public Long save(Product product) {
        String sql = "INSERT INTO products (name, description, price, stock_quantity, image_url, " +
                    "category_id, brand, sku, created_at, updated_at, is_active) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"product_id"});
            ps.setString(1, product.getName());
            ps.setString(2, product.getDescription());
            ps.setBigDecimal(3, product.getPrice());
            ps.setInt(4, product.getStockQuantity());
            ps.setString(5, product.getImageUrl());
            ps.setLong(6, product.getCategoryId());
            ps.setString(7, product.getBrand());
            ps.setString(8, product.getSku());
            ps.setTimestamp(9, Timestamp.valueOf(LocalDateTime.now()));
            ps.setTimestamp(10, Timestamp.valueOf(LocalDateTime.now()));
            ps.setBoolean(11, true);
            return ps;
        }, keyHolder);
        
        Number key = keyHolder.getKey();
        if (key != null) {
            return key.longValue();
        }
        throw new RuntimeException("Failed to generate product ID");
    }

    @Override
    public boolean update(Product product) {
        String sql = "UPDATE products SET name = ?, description = ?, price = ?, " +
                    "stock_quantity = ?, image_url = ?, category_id = ?, brand = ?, " +
                    "sku = ?, updated_at = ?, is_active = ? WHERE product_id = ?";
        
        int rowsAffected = jdbcTemplate.update(sql,
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getImageUrl(),
                product.getCategoryId(),
                product.getBrand(),
                product.getSku(),
                Timestamp.valueOf(LocalDateTime.now()),
                product.isActive(),
                product.getProductId());
        
        return rowsAffected > 0;
    }

    @Override
    public boolean delete(Long productId) {
        try {
            // First delete related order_items to avoid foreign key constraint
            String deleteOrderItemsSql = "DELETE FROM order_items WHERE product_id = ?";
            System.out.println("DEBUG: Deleting order_items for product_id: " + productId);
            int orderItemsDeleted = jdbcTemplate.update(deleteOrderItemsSql, productId);
            System.out.println("DEBUG: Deleted " + orderItemsDeleted + " order_items");
            
            // Then delete the product
            String sql = "DELETE FROM products WHERE product_id = ?";
            System.out.println("DEBUG: Executing hard delete SQL: " + sql + " with productId: " + productId);
            int rowsAffected = jdbcTemplate.update(sql, productId);
            System.out.println("DEBUG: Rows affected by delete: " + rowsAffected);
            return rowsAffected > 0;
        } catch (RuntimeException e) {
            System.err.println("ERROR in delete: " + e.getMessage());
            throw e; // Re-throw instead of printStackTrace
        }
    }

    @Override
    public int deleteProductsByIds(List<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) return 0;
        
        try {
            // First delete related order_items to avoid foreign key constraint violations
            StringBuilder deleteOrderItemsSql = new StringBuilder("DELETE FROM order_items WHERE product_id IN (");
            for (int i = 0; i < productIds.size(); i++) {
                deleteOrderItemsSql.append("?");
                if (i < productIds.size() - 1) deleteOrderItemsSql.append(",");
            }
            deleteOrderItemsSql.append(")");
            
            jdbcTemplate.update(deleteOrderItemsSql.toString(), productIds.toArray());
            
            // Then delete the products
            StringBuilder sql = new StringBuilder("DELETE FROM products WHERE product_id IN (");
            for (int i = 0; i < productIds.size(); i++) {
                sql.append("?");
                if (i < productIds.size() - 1) sql.append(",");
            }
            sql.append(")");
            
            return jdbcTemplate.update(sql.toString(), productIds.toArray());
        } catch (RuntimeException e) {
            System.err.println("Error deleting multiple products: " + e.getMessage());
            throw e; // Re-throw to maintain the exception behavior
        }
    }

    @Override
    public Product findById(Long productId) {
        String sql = "SELECT * FROM products WHERE product_id = ?";
        List<Product> products = jdbcTemplate.query(sql, productRowMapper, productId);
        return products.isEmpty() ? null : products.get(0);
    }

    @Override
    public List<Product> findAll() {
        String sql = "SELECT * FROM products ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, productRowMapper);
    }

    @Override
    public List<Product> findAllActive() {
        String sql = "SELECT * FROM products WHERE is_active = true ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, productRowMapper);
    }

    @Override
    public List<Product> findByCategory(Long categoryId) {
        String sql = "SELECT * FROM products WHERE category_id = ? AND is_active = true ORDER BY name";
        return jdbcTemplate.query(sql, productRowMapper, categoryId);
    }

    @Override
    public List<Product> searchProducts(String searchTerm) {
        String sql = "SELECT * FROM products WHERE (name LIKE ? OR description LIKE ?) AND is_active = true ORDER BY name";
        String searchPattern = "%" + searchTerm + "%";
        return jdbcTemplate.query(sql, productRowMapper, searchPattern, searchPattern);
    }

    @Override
    public boolean updateStock(Long productId, Integer newQuantity) {
        String sql = "UPDATE products SET stock_quantity = ?, updated_at = ? WHERE product_id = ?";
        int rowsAffected = jdbcTemplate.update(sql, newQuantity, Timestamp.valueOf(LocalDateTime.now()), productId);
        return rowsAffected > 0;
    }
}