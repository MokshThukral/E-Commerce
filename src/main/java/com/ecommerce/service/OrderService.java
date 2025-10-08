package com.ecommerce.service;

import java.util.List;

import com.ecommerce.model.Order;
import com.ecommerce.model.OrderItem;

/**
 * Service interface for Order-related business operations
 */
public interface OrderService {
    
    /**
     * Create a new order
     * @param order Order object
     * @param orderItems List of order items
     * @return Order object with generated ID
     * @throws Exception if validation fails or insufficient stock
     */
    Order createOrder(Order order, List<OrderItem> orderItems) throws Exception;
    
    /**
     * Get order by ID
     * @param orderId Order ID
     * @return Order object if found, null otherwise
     */
    Order getOrderById(Long orderId);
    
    /**
     * Get orders by user ID
     * @param userId User ID
     * @return List of orders for the user
     */
    List<Order> getOrdersByUserId(Long userId);
    
    /**
     * Get all orders
     * @return List of all orders
     */
    List<Order> getAllOrders();
    
    /**
     * Update order status
     * @param orderId Order ID
     * @param newStatus New status
     * @return true if update successful, false otherwise
     */
    boolean updateOrderStatus(Long orderId, String newStatus);
    
    /**
     * Update payment status
     * @param orderId Order ID
     * @param paymentStatus New payment status
     * @return true if update successful, false otherwise
     */
    boolean updatePaymentStatus(Long orderId, String paymentStatus);
    
    /**
     * Cancel order
     * @param orderId Order ID
     * @return true if cancellation successful, false otherwise
     */
    boolean cancelOrder(Long orderId);
    
    /**
     * Get order items for an order
     * @param orderId Order ID
     * @return List of order items
     */
    List<OrderItem> getOrderItems(Long orderId);
    
    /**
     * Get orders by status
     * @param status Order status
     * @return List of orders with the specified status
     */
    List<Order> getOrdersByStatus(String status);
}