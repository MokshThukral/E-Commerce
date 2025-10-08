package com.ecommerce.dao;

import java.util.List;

import com.ecommerce.model.Order;

/**
 * Data Access Object interface for Order entity
 */
public interface OrderDao {
    
    /**
     * Save a new order to the database
     * @param order Order object to save
     * @return Generated order ID
     */
    Long save(Order order);
    
    /**
     * Update an existing order
     * @param order Order object with updated information
     * @return true if update was successful, false otherwise
     */
    boolean update(Order order);
    
    /**
     * Find an order by ID
     * @param orderId ID of the order to find
     * @return Order object if found, null otherwise
     */
    Order findById(Long orderId);
    
    /**
     * Get all orders
     * @return List of all orders
     */
    List<Order> findAll();
    
    /**
     * Find orders by user ID
     * @param userId User ID to filter by
     * @return List of orders for the specified user
     */
    List<Order> findByUserId(Long userId);
    
    /**
     * Find orders by status
     * @param status Order status to filter by
     * @return List of orders with the specified status
     */
    List<Order> findByStatus(String status);
    
    /**
     * Update order status
     * @param orderId ID of the order
     * @param newStatus New status for the order
     * @return true if update was successful, false otherwise
     */
    boolean updateStatus(Long orderId, String newStatus);
    
    /**
     * Update payment status
     * @param orderId ID of the order
     * @param paymentStatus New payment status
     * @return true if update was successful, false otherwise
     */
    boolean updatePaymentStatus(Long orderId, String paymentStatus);
}