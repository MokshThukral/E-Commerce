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

import com.ecommerce.model.Order;

/**
 * JDBC implementation of OrderDao
 */
@Repository
public class OrderDaoImpl implements OrderDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // RowMapper for Order using lambda expression
    private final RowMapper<Order> orderRowMapper = (rs, rowNum) -> {
        Order order = new Order();
        order.setOrderId(rs.getLong("order_id"));
        order.setUserId(rs.getLong("user_id"));
        
        Timestamp orderDate = rs.getTimestamp("order_date");
        if (orderDate != null) {
            order.setOrderDate(orderDate.toLocalDateTime());
        }
        
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setStatus(rs.getString("status"));
        order.setShippingAddress(rs.getString("shipping_address"));
        order.setBillingAddress(rs.getString("billing_address"));
        order.setPaymentMethod(rs.getString("payment_method"));
        order.setPaymentStatus(rs.getString("payment_status"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            order.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            order.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return order;
    };

    @Override
    public Long save(Order order) {
        String sql = "INSERT INTO orders (user_id, order_date, total_amount, status, " +
                    "shipping_address, billing_address, payment_method, payment_status, " +
                    "created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"order_id"});
            ps.setLong(1, order.getUserId());
            ps.setTimestamp(2, Timestamp.valueOf(order.getOrderDate() != null ? order.getOrderDate() : LocalDateTime.now()));
            ps.setBigDecimal(3, order.getTotalAmount());
            ps.setString(4, order.getStatus() != null ? order.getStatus() : "PENDING");
            ps.setString(5, order.getShippingAddress());
            ps.setString(6, order.getBillingAddress());
            ps.setString(7, order.getPaymentMethod());
            ps.setString(8, order.getPaymentStatus() != null ? order.getPaymentStatus() : "PENDING");
            ps.setTimestamp(9, Timestamp.valueOf(LocalDateTime.now()));
            ps.setTimestamp(10, Timestamp.valueOf(LocalDateTime.now()));
            return ps;
        }, keyHolder);
        
        Number key = keyHolder.getKey();
        if (key != null) {
            return key.longValue();
        }
        throw new RuntimeException("Failed to generate order ID");
    }

    @Override
    public boolean update(Order order) {
        String sql = "UPDATE orders SET total_amount = ?, status = ?, shipping_address = ?, " +
                    "billing_address = ?, payment_method = ?, payment_status = ?, updated_at = ? " +
                    "WHERE order_id = ?";
        
        int rowsAffected = jdbcTemplate.update(sql,
                order.getTotalAmount(),
                order.getStatus(),
                order.getShippingAddress(),
                order.getBillingAddress(),
                order.getPaymentMethod(),
                order.getPaymentStatus(),
                Timestamp.valueOf(LocalDateTime.now()),
                order.getOrderId());
        
        return rowsAffected > 0;
    }

    @Override
    public Order findById(Long orderId) {
        String sql = "SELECT * FROM orders WHERE order_id = ?";
        List<Order> orders = jdbcTemplate.query(sql, orderRowMapper, orderId);
        return orders.isEmpty() ? null : orders.get(0);
    }

    @Override
    public List<Order> findAll() {
        String sql = "SELECT * FROM orders ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, orderRowMapper);
    }

    @Override
    public List<Order> findByUserId(Long userId) {
        String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, orderRowMapper, userId);
    }

    @Override
    public List<Order> findByStatus(String status) {
        String sql = "SELECT * FROM orders WHERE status = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, orderRowMapper, status);
    }

    @Override
    public boolean updateStatus(Long orderId, String newStatus) {
        String sql = "UPDATE orders SET status = ?, updated_at = ? WHERE order_id = ?";
        int rowsAffected = jdbcTemplate.update(sql, newStatus, Timestamp.valueOf(LocalDateTime.now()), orderId);
        return rowsAffected > 0;
    }

    @Override
    public boolean updatePaymentStatus(Long orderId, String paymentStatus) {
        String sql = "UPDATE orders SET payment_status = ?, updated_at = ? WHERE order_id = ?";
        int rowsAffected = jdbcTemplate.update(sql, paymentStatus, Timestamp.valueOf(LocalDateTime.now()), orderId);
        return rowsAffected > 0;
    }
}