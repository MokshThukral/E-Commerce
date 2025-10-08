package com.ecommerce.service;

import java.util.List;

import com.ecommerce.model.Product;

/**
 * Service interface for Product-related business operations
 */
public interface ProductService {
    
    /**
     * Add a new product
     * @param product Product object to add
     * @return Product object with generated ID
     * @throws Exception if validation fails
     */
    Product addProduct(Product product) throws Exception;
    
    /**
     * Update existing product
     * @param product Product object with updated information
     * @return true if update successful, false otherwise
     */
    boolean updateProduct(Product product);
    
    /**
     * Get product by ID
     * @param productId Product ID
     * @return Product object if found, null otherwise
     */
    Product getProductById(Long productId);
    
    /**
     * Get all active products
     * @return List of active products
     */
    List<Product> getAllActiveProducts();
    
    /**
     * Get products by category
     * @param categoryId Category ID
     * @return List of products in the specified category
     */
    List<Product> getProductsByCategory(Long categoryId);
    
    /**
     * Search products by name or description
     * @param searchTerm Search term
     * @return List of matching products
     */
    List<Product> searchProducts(String searchTerm);
    
    /**
     * Update product stock
     * @param productId Product ID
     * @param newQuantity New stock quantity
     * @return true if update successful, false otherwise
     */
    boolean updateProductStock(Long productId, Integer newQuantity);
    
    /**
     * Check if product is available in requested quantity
     * @param productId Product ID
     * @param requestedQuantity Requested quantity
     * @return true if available, false otherwise
     */
    boolean isProductAvailable(Long productId, Integer requestedQuantity);
    
    /**
     * Deactivate product
     * @param productId Product ID to deactivate
     * @return true if deactivation successful, false otherwise
     */
    boolean deactivateProduct(Long productId);
    
    /**
     * Get products with low stock (less than specified threshold)
     * @param threshold Stock threshold
     * @return List of products with low stock
     */
    List<Product> getLowStockProducts(Integer threshold);
    
    /**
     * Get all products (including inactive)
     * @return List of all products
     */
    List<Product> getAllProducts();
    
    /**
     * Delete product permanently
     * @param productId Product ID to delete
     * @return true if deletion successful, false otherwise
     */
    boolean deleteProduct(Long productId);
    
    /**
     * Delete multiple products by their IDs
     * @param productIds List of product IDs to delete
     * @return number of products deleted
     */
    int deleteProductsByIds(List<Long> productIds);
}