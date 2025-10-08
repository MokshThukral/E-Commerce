package com.ecommerce.dao;

import com.ecommerce.model.OrderItem;
import java.util.List;

/**
 * Data Access Object interface for OrderItem entity
 */
public interface OrderItemDao {
    
    /**
     * Save a new order item to the database
     * @param orderItem OrderItem object to save
     * @return Generated order item ID
     */
    Long save(OrderItem orderItem);
    
    /**
     * Update an existing order item
     * @param orderItem OrderItem object with updated information
     * @return true if update was successful, false otherwise
     */
    boolean update(OrderItem orderItem);
    
    /**
     * Delete an order item by ID
     * @param orderItemId ID of the order item to delete
     * @return true if deletion was successful, false otherwise
     */
    boolean delete(Long orderItemId);
    
    /**
     * Find an order item by ID
     * @param orderItemId ID of the order item to find
     * @return OrderItem object if found, null otherwise
     */
    OrderItem findById(Long orderItemId);
    
    /**
     * Get all order items for a specific order
     * @param orderId Order ID to filter by
     * @return List of order items for the specified order
     */
    List<OrderItem> findByOrderId(Long orderId);
    
    /**
     * Get all order items for a specific product
     * @param productId Product ID to filter by
     * @return List of order items for the specified product
     */
    List<OrderItem> findByProductId(Long productId);
    
    /**
     * Delete all order items for a specific order
     * @param orderId Order ID
     * @return true if deletion was successful, false otherwise
     */
    boolean deleteByOrderId(Long orderId);
}