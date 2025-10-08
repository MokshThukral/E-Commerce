import React from 'react';
import { useCart } from '../context/CartContext';
import axios from 'axios';
import './Cart.css';

const API_BASE_URL = 'http://localhost:8080/api';

const Cart = ({ user }) => {
  const { 
    cartItems, 
    isCartOpen, 
    setIsCartOpen, 
    removeFromCart, 
    updateQuantity, 
    clearCart, 
    getCartTotal 
  } = useCart();

  if (!isCartOpen) return null;

  const handleCreateOrder = async () => {
    if (!user) {
      alert('Please login to create an order');
      return;
    }

    if (cartItems.length === 0) {
      alert('Your cart is empty');
      return;
    }

    try {
      // Check user ID - User model has userId field
      const userId = user.userId;
      
      if (!userId) {
        console.error('User ID not found in user object:', user);
        alert('User ID is missing. Please log in again.');
        return;
      }

      const orderItems = cartItems.map(item => ({
        productId: item.productId,
        quantity: item.quantity,
        price: parseFloat(item.price) // Ensure it's a proper number
      }));

      const orderData = {
        userId: userId,
        orderItems: orderItems,
        totalAmount: parseFloat(getCartTotal().toFixed(2)), // Ensure proper number format
        status: 'PENDING'
      };

      console.log('Creating order with data:', orderData);
      console.log('User data:', user);
      console.log('Detected user ID:', userId);

      const response = await axios.post(`${API_BASE_URL}/orders`, orderData, {
        headers: {
          'Content-Type': 'application/json',
        }
      });
      
      console.log('Order creation response:', response);
      
      if (response.status === 200 || response.status === 201) {
        alert('Order created successfully!');
        clearCart();
        setIsCartOpen(false);
      }
    } catch (error) {
      console.error('Error creating order:', error);
      console.error('Error response:', error.response);
      console.error('Error message:', error.message);
      
      let errorMessage = 'Failed to create order. Please try again.';
      
      if (error.response) {
        // Server responded with error status
        const responseData = error.response.data;
        if (typeof responseData === 'string') {
          errorMessage = `Server error: ${error.response.status} - ${responseData}`;
        } else if (responseData && responseData.message) {
          errorMessage = `Server error: ${responseData.message}`;
        } else {
          errorMessage = `Server error: ${error.response.status} - ${error.response.statusText}`;
        }
      } else if (error.request) {
        // Request was made but no response received
        errorMessage = 'No response from server. Please check your connection.';
      }
      
      alert(errorMessage);
    }
  };

  return (
    <div className="cart-overlay">
      <div className="cart-modal">
        <div className="cart-header">
          <h2>Shopping Cart</h2>
          <button 
            onClick={() => setIsCartOpen(false)}
            className="close-btn"
          >
            ✕
          </button>
        </div>

        <div className="cart-content">
          {cartItems.length === 0 ? (
            <div className="empty-cart">
              <p>Your cart is empty</p>
              <button 
                onClick={() => setIsCartOpen(false)}
                className="btn btn-primary"
              >
                Continue Shopping
              </button>
            </div>
          ) : (
            <>
              <div className="cart-items">
                {cartItems.map(item => (
                  <div key={item.productId} className="cart-item">
                    <div className="item-info">
                      <h4>{item.name}</h4>
                      <p className="item-price">${item.price}</p>
                    </div>
                    
                    <div className="quantity-controls">
                      <button 
                        onClick={() => updateQuantity(item.productId, item.quantity - 1)}
                        className="qty-btn"
                      >
                        -
                      </button>
                      <span className="quantity">{item.quantity}</span>
                      <button 
                        onClick={() => updateQuantity(item.productId, item.quantity + 1)}
                        className="qty-btn"
                        disabled={item.quantity >= item.stockQuantity}
                      >
                        +
                      </button>
                    </div>
                    
                    <div className="item-total">
                      ${(item.price * item.quantity).toFixed(2)}
                    </div>
                    
                    <button 
                      onClick={() => removeFromCart(item.productId)}
                      className="remove-btn"
                    >
                      🗑️
                    </button>
                  </div>
                ))}
              </div>

              <div className="cart-footer">
                <div className="cart-total">
                  <strong>Total: ${getCartTotal().toFixed(2)}</strong>
                </div>
                
                <div className="cart-actions">
                  <button 
                    onClick={clearCart}
                    className="btn btn-secondary"
                  >
                    Clear Cart
                  </button>
                  <button 
                    onClick={handleCreateOrder}
                    className="btn btn-primary"
                  >
                    Create Order
                  </button>
                </div>
              </div>
            </>
          )}
        </div>
      </div>
    </div>
  );
};

export default Cart;