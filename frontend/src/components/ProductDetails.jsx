import React from 'react';
import './ProductDetails.css';

const ProductDetails = ({ product, onClose, user }) => {
  if (!product) return null;

  const handleBackdropClick = (e) => {
    if (e.target === e.currentTarget) {
      onClose();
    }
  };

  return (
    <div className="modal-backdrop" onClick={handleBackdropClick}>
      <div className="product-details-modal">
        <div className="modal-header">
          <h2>Product Details</h2>
          <button onClick={onClose} className="close-button">×</button>
        </div>
        
        <div className="modal-body">
          <div className="product-details-content">
            <div className="product-main-info">
              <h3 className="product-title">{product.name}</h3>
              <p className="product-id">Product ID: {product.productId}</p>
            </div>
            
            <div className="product-description-section">
              <h4>Description</h4>
              <p className="product-description">{product.description}</p>
            </div>
            
            <div className="product-specs">
              <div className="spec-item">
                <span className="spec-label">Price:</span>
                <span className="spec-value price">${product.price}</span>
              </div>
              
              <div className="spec-item">
                <span className="spec-label">Stock Quantity:</span>
                <span className={`spec-value stock ${product.stockQuantity < 10 ? 'low-stock' : ''}`}>
                  {product.stockQuantity}
                  {product.stockQuantity < 10 && product.stockQuantity > 0 && ' (Low Stock)'}
                  {product.stockQuantity === 0 && ' (Out of Stock)'}
                </span>
              </div>
              
              {product.categoryId && (
                <div className="spec-item">
                  <span className="spec-label">Category:</span>
                  <span className="spec-value">Category {product.categoryId}</span>
                </div>
              )}
              
              {product.createdAt && (
                <div className="spec-item">
                  <span className="spec-label">Created:</span>
                  <span className="spec-value">{new Date(product.createdAt).toLocaleDateString()}</span>
                </div>
              )}
              
              {product.updatedAt && (
                <div className="spec-item">
                  <span className="spec-label">Last Updated:</span>
                  <span className="spec-value">{new Date(product.updatedAt).toLocaleDateString()}</span>
                </div>
              )}
            </div>
            
            <div className="product-actions">
              {user && user.role === 'CUSTOMER' && product.stockQuantity > 0 && (
                <button className="btn btn-primary">
                  Add to Cart
                </button>
              )}
              
              {user && user.role === 'CUSTOMER' && product.stockQuantity === 0 && (
                <div className="out-of-stock-message">
                  This product is currently out of stock
                </div>
              )}
              
              {!user && (
                <div className="login-message">
                  <p>Please <a href="/login">login</a> to purchase this product</p>
                </div>
              )}
              
              {user && user.role === 'ADMIN' && (
                <div className="admin-actions">
                  <p className="admin-note">Admin View - Product management available in main products page</p>
                </div>
              )}
            </div>
          </div>
        </div>
        
        <div className="modal-footer">
          <button onClick={onClose} className="btn btn-secondary">
            Close
          </button>
        </div>
      </div>
    </div>
  );
};

export default ProductDetails;