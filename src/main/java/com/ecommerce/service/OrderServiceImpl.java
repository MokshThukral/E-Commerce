package com.ecommerce.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.dao.OrderDao;
import com.ecommerce.dao.OrderItemDao;
import com.ecommerce.dao.ProductDao;
import com.ecommerce.model.Order;
import com.ecommerce.model.OrderItem;
import com.ecommerce.model.Product;

/**
 * Implementation of OrderService
 */
@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderDao orderDao;
    
    @Autowired
    private OrderItemDao orderItemDao;
    
    @Autowired
    private ProductDao productDao;

    @Override
    public Order createOrder(Order order, List<OrderItem> orderItems) throws Exception {
        // Validate input
        validateOrderForCreation(order, orderItems);
        
        // Check product availability and calculate total
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (OrderItem item : orderItems) {
            Product product = productDao.findById(item.getProductId());
            if (product == null || !product.isActive()) {
                throw new Exception("Product with ID " + item.getProductId() + " not found or inactive");
            }
            
            if (product.getStockQuantity() < item.getQuantity()) {
                throw new Exception("Insufficient stock for product: " + product.getName() + 
                                  ". Available: " + product.getStockQuantity() + 
                                  ", Requested: " + item.getQuantity());
            }
            
            // Set unit price from product and calculate total price
            item.setUnitPrice(product.getPrice());
            item.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            totalAmount = totalAmount.add(item.getTotalPrice());
        }
        
        // Set order details
        order.setTotalAmount(totalAmount);
        order.setOrderDate(LocalDateTime.now());
        if (order.getStatus() == null) {
            order.setStatus("PENDING");
        }
        if (order.getPaymentStatus() == null) {
            order.setPaymentStatus("PENDING");
        }
        
        // Save order
        Long orderId = orderDao.save(order);
        order.setOrderId(orderId);
        
        // Save order items
        for (OrderItem item : orderItems) {
            item.setOrderId(orderId);
            orderItemDao.save(item);
            
            // Update product stock
            Product product = productDao.findById(item.getProductId());
            int newStock = product.getStockQuantity() - item.getQuantity();
            productDao.updateStock(item.getProductId(), newStock);
        }
        
        return order;
    }

    @Override
    public Order getOrderById(Long orderId) {
        if (orderId == null) {
            return null;
        }
        return orderDao.findById(orderId);
    }

    @Override
    public List<Order> getOrdersByUserId(Long userId) {
        if (userId == null) {
            return List.of();
        }
        return orderDao.findByUserId(userId);
    }

    @Override
    public List<Order> getAllOrders() {
        return orderDao.findAll();
    }

    @Override
    public boolean updateOrderStatus(Long orderId, String newStatus) {
        if (orderId == null || newStatus == null || newStatus.trim().isEmpty()) {
            return false;
        }
        
        // Validate status
        List<String> validStatuses = List.of("PENDING", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED");
        if (!validStatuses.contains(newStatus.toUpperCase())) {
            return false;
        }
        
        return orderDao.updateStatus(orderId, newStatus.toUpperCase());
    }

    @Override
    public boolean updatePaymentStatus(Long orderId, String paymentStatus) {
        if (orderId == null || paymentStatus == null || paymentStatus.trim().isEmpty()) {
            return false;
        }
        
        // Validate payment status
        List<String> validStatuses = List.of("PENDING", "PAID", "FAILED", "REFUNDED");
        if (!validStatuses.contains(paymentStatus.toUpperCase())) {
            return false;
        }
        
        return orderDao.updatePaymentStatus(orderId, paymentStatus.toUpperCase());
    }

    @Override
    public boolean cancelOrder(Long orderId) {
        if (orderId == null) {
            return false;
        }
        
        Order order = orderDao.findById(orderId);
        if (order == null) {
            return false;
        }
        
        // Only allow cancellation if order is not shipped or delivered
        if ("SHIPPED".equals(order.getStatus()) || "DELIVERED".equals(order.getStatus())) {
            return false;
        }
        
        // Restore product stock
        List<OrderItem> orderItems = orderItemDao.findByOrderId(orderId);
        for (OrderItem item : orderItems) {
            Product product = productDao.findById(item.getProductId());
            if (product != null) {
                int newStock = product.getStockQuantity() + item.getQuantity();
                productDao.updateStock(item.getProductId(), newStock);
            }
        }
        
        // Update order status
        return orderDao.updateStatus(orderId, "CANCELLED");
    }

    @Override
    public List<OrderItem> getOrderItems(Long orderId) {
        if (orderId == null) {
            return List.of();
        }
        return orderItemDao.findByOrderId(orderId);
    }

    @Override
    public List<Order> getOrdersByStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return getAllOrders();
        }
        return orderDao.findByStatus(status.toUpperCase());
    }

    /**
     * Validate order data for creation
     */
    private void validateOrderForCreation(Order order, List<OrderItem> orderItems) throws Exception {
        if (order == null) {
            throw new Exception("Order object cannot be null");
        }
        
        if (order.getUserId() == null) {
            throw new Exception("User ID is required");
        }
        
        if (orderItems == null || orderItems.isEmpty()) {
            throw new Exception("Order must contain at least one item");
        }
        
        for (OrderItem item : orderItems) {
            if (item.getProductId() == null) {
                throw new Exception("Product ID is required for all order items");
            }
            
            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                throw new Exception("Quantity must be greater than 0");
            }
        }
    }
}