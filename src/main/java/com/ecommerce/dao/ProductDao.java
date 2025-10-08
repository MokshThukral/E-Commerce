package com.ecommerce.dao;

import java.util.List;

import com.ecommerce.model.Product;

/**
 * Data Access Object interface for Product entity
 */
public interface ProductDao {
    
    /**
     * Save a new product to the database
     * @param product Product object to save
     * @return Generated product ID
     */
    Long save(Product product);
    
    /**
     * Update an existing product
     * @param product Product object with updated information
     * @return true if update was successful, false otherwise
     */
    boolean update(Product product);
    
    /**
     * Delete a product by ID (hard delete)
     * @param productId ID of the product to delete
     * @return true if deletion was successful, false otherwise
     */
    boolean delete(Long productId);

    /**
     * Delete multiple products by IDs (hard delete)
     * @param productIds List of product IDs to delete
     * @return number of products deleted
     */
    int deleteProductsByIds(List<Long> productIds);
    
    /**
     * Find a product by ID
     * @param productId ID of the product to find
     * @return Product object if found, null otherwise
     */
    Product findById(Long productId);
    
    /**
     * Get all products
     * @return List of all products
     */
    List<Product> findAll();
    
    /**
     * Get all active products
     * @return List of active products
     */
    List<Product> findAllActive();
    
    /**
     * Find products by category
     * @param categoryId Category ID to filter by
     * @return List of products in the specified category
     */
    List<Product> findByCategory(Long categoryId);
    
    /**
     * Search products by name or description
     * @param searchTerm Search term to look for
     * @return List of matching products
     */
    List<Product> searchProducts(String searchTerm);
    
    /**
     * Update product stock quantity
     * @param productId ID of the product
     * @param newQuantity New stock quantity
     * @return true if update was successful, false otherwise
     */
    boolean updateStock(Long productId, Integer newQuantity);
}