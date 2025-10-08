package com.ecommerce.dao;

import java.sql.PreparedStatement;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.ecommerce.model.OrderItem;

/**
 * JDBC implementation of OrderItemDao
 */
@Repository
public class OrderItemDaoImpl implements OrderItemDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // RowMapper for OrderItem using lambda expression
    private final RowMapper<OrderItem> orderItemRowMapper = (rs, rowNum) -> {
        OrderItem orderItem = new OrderItem();
        orderItem.setOrderItemId(rs.getLong("order_item_id"));
        orderItem.setOrderId(rs.getLong("order_id"));
        orderItem.setProductId(rs.getLong("product_id"));
        orderItem.setQuantity(rs.getInt("quantity"));
        orderItem.setUnitPrice(rs.getBigDecimal("unit_price"));
        orderItem.setTotalPrice(rs.getBigDecimal("total_price"));
        return orderItem;
    };

    @Override
    public Long save(OrderItem orderItem) {
        String sql = "INSERT INTO order_items (order_id, product_id, quantity, unit_price, total_price) " +
                    "VALUES (?, ?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"order_item_id"});
            ps.setLong(1, orderItem.getOrderId());
            ps.setLong(2, orderItem.getProductId());
            ps.setInt(3, orderItem.getQuantity());
            ps.setBigDecimal(4, orderItem.getUnitPrice());
            ps.setBigDecimal(5, orderItem.getTotalPrice());
            return ps;
        }, keyHolder);
        
        Number key = keyHolder.getKey();
        if (key != null) {
            return key.longValue();
        }
        throw new RuntimeException("Failed to generate order item ID");
    }

    @Override
    public boolean update(OrderItem orderItem) {
        String sql = "UPDATE order_items SET quantity = ?, unit_price = ?, total_price = ? " +
                    "WHERE order_item_id = ?";
        
        int rowsAffected = jdbcTemplate.update(sql,
                orderItem.getQuantity(),
                orderItem.getUnitPrice(),
                orderItem.getTotalPrice(),
                orderItem.getOrderItemId());
        
        return rowsAffected > 0;
    }

    @Override
    public boolean delete(Long orderItemId) {
        String sql = "DELETE FROM order_items WHERE order_item_id = ?";
        int rowsAffected = jdbcTemplate.update(sql, orderItemId);
        return rowsAffected > 0;
    }

    @Override
    public OrderItem findById(Long orderItemId) {
        String sql = "SELECT * FROM order_items WHERE order_item_id = ?";
        List<OrderItem> orderItems = jdbcTemplate.query(sql, orderItemRowMapper, orderItemId);
        return orderItems.isEmpty() ? null : orderItems.get(0);
    }

    @Override
    public List<OrderItem> findByOrderId(Long orderId) {
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        return jdbcTemplate.query(sql, orderItemRowMapper, orderId);
    }

    @Override
    public List<OrderItem> findByProductId(Long productId) {
        String sql = "SELECT * FROM order_items WHERE product_id = ?";
        return jdbcTemplate.query(sql, orderItemRowMapper, productId);
    }

    @Override
    public boolean deleteByOrderId(Long orderId) {
        String sql = "DELETE FROM order_items WHERE order_id = ?";
        int rowsAffected = jdbcTemplate.update(sql, orderId);
        return rowsAffected > 0;
    }
}