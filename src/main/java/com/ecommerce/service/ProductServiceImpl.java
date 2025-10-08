package com.ecommerce.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.dao.ProductDao;
import com.ecommerce.model.Product;

/**
 * Implementation of ProductService
 */
@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductDao productDao;

    @Override
    public Product addProduct(Product product) throws Exception {
        // Validate input
        validateProductForAdd(product);
        
        // Save product and get generated ID
        Long productId = productDao.save(product);
        product.setProductId(productId);
        
        return product;
    
    }


    @Override
    public boolean updateProduct(Product product) {
        if (product == null || product.getProductId() == null) {
            return false;
        }
        
        try {
            validateProductForUpdate(product);
            return productDao.update(product);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public Product getProductById(Long productId) {
        if (productId == null) {
            return null;
        }
        return productDao.findById(productId);
    }

    @Override
    public List<Product> getAllActiveProducts() {
        return productDao.findAllActive();
    }

    @Override
    public List<Product> getProductsByCategory(Long categoryId) {
        if (categoryId == null) {
            return getAllActiveProducts();
        }
        return productDao.findByCategory(categoryId);
    }

    @Override
    public List<Product> searchProducts(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllActiveProducts();
        }
        return productDao.searchProducts(searchTerm.trim());
    }

    @Override
    public boolean updateProductStock(Long productId, Integer newQuantity) {
        if (productId == null || newQuantity == null || newQuantity < 0) {
            return false;
        }
        return productDao.updateStock(productId, newQuantity);
    }

    @Override
    public boolean isProductAvailable(Long productId, Integer requestedQuantity) {
        if (productId == null || requestedQuantity == null || requestedQuantity <= 0) {
            return false;
        }
        
        Product product = productDao.findById(productId);
        if (product == null || !product.isActive()) {
            return false;
        }
        
        return product.getStockQuantity() >= requestedQuantity;
    }

    @Override
    public boolean deactivateProduct(Long productId) {
        if (productId == null) {
            return false;
        }
        return productDao.delete(productId);
    }

    @Override
    public List<Product> getLowStockProducts(Integer threshold) {
        // This would need additional DAO method, for now return empty list
        return getAllActiveProducts().stream()
                .filter(p -> p.getStockQuantity() < threshold)
                .toList();
    }

    /**
     * Validate product data for adding
     */
    private void validateProductForAdd(Product product) throws Exception {
        if (product == null) {
            throw new Exception("Product object cannot be null");
        }
        
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new Exception("Product name is required");
        }
        
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new Exception("Product price must be greater than 0");
        }
        
        if (product.getStockQuantity() == null || product.getStockQuantity() < 0) {
            throw new Exception("Stock quantity cannot be negative");
        }
        
        if (product.getCategoryId() == null) {
            throw new Exception("Category is required");
        }
    }

    /**
     * Validate product data for update
     */
    private void validateProductForUpdate(Product product) throws Exception {
        if (product == null) {
            throw new Exception("Product object cannot be null");
        }
        
        if (product.getProductId() == null) {
            throw new Exception("Product ID is required for update");
        }
        
        if (product.getName() != null && product.getName().trim().isEmpty()) {
            throw new Exception("Product name cannot be empty");
        }
        
        if (product.getPrice() != null && product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new Exception("Product price must be greater than 0");
        }
        
        if (product.getStockQuantity() != null && product.getStockQuantity() < 0) {
            throw new Exception("Stock quantity cannot be negative");
        }
    }
    
    @Override
    public List<Product> getAllProducts() {
        return productDao.findAll();
    }
    
    @Override
    public boolean deleteProduct(Long productId) {
        try {
            System.out.println("DEBUG: ProductService.deleteProduct called with productId: " + productId);
            boolean result = productDao.delete(productId);
            System.out.println("DEBUG: ProductDao.delete returned: " + result);
            return result;
        } catch (RuntimeException e) {
            System.err.println("Error deleting product: " + e.getMessage());
            throw e; // Re-throw to maintain the exception behavior
        }
    }
    
    @Override
    public int deleteProductsByIds(List<Long> productIds) {
        try {
            System.out.println("DEBUG: ProductService.deleteProductsByIds called with productIds: " + productIds);
            int result = productDao.deleteProductsByIds(productIds);
            System.out.println("DEBUG: ProductDao.deleteProductsByIds returned: " + result);
            return result;
        } catch (RuntimeException e) {
            System.err.println("Error deleting products: " + e.getMessage());
            throw e; // Re-throw to maintain the exception behavior
        }
    }
}