import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './Orders.css';

const API_BASE_URL = 'http://localhost:8080/api';

const Orders = ({ user }) => {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [products, setProducts] = useState({});
  const [users, setUsers] = useState({});

  useEffect(() => {
    fetchOrders();
    fetchProducts();
    if (user.role === 'ADMIN') {
      fetchUsers();
    }
  }, [user]);

  const fetchUsers = async () => {
    try {
      const response = await axios.get(`${API_BASE_URL}/users/all`);
      // Create a map of userId -> user for easy lookup
      const userMap = {};
      response.data.forEach(userData => {
        userMap[userData.userId] = userData;
      });
      setUsers(userMap);
    } catch (err) {
      console.error('Error fetching users:', err);
    }
  };

  const fetchProducts = async () => {
    try {
      const response = await axios.get(`${API_BASE_URL}/products`);
      // Create a map of productId -> product for easy lookup
      const productMap = {};
      response.data.forEach(product => {
        productMap[product.productId] = product;
      });
      setProducts(productMap);
    } catch (err) {
      console.error('Error fetching products:', err);
    }
  };

  const fetchOrders = async () => {
    try {
      setLoading(true);
      let response;
      
      if (user.role === 'ADMIN') {
        // Admin can see all orders
        response = await axios.get(`${API_BASE_URL}/orders`);
      } else {
        // Customer can only see their own orders
        response = await axios.get(`${API_BASE_URL}/orders/user/${user.userId}`);
      }
      
      setOrders(response.data);
      setError('');
    } catch (err) {
      console.error('Error fetching orders:', err);
      setError('Failed to load orders. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const getOrderDetails = async (orderId) => {
    try {
      const response = await axios.get(`${API_BASE_URL}/orders/${orderId}/details`);
      console.log('Order details response:', response.data);
      setSelectedOrder(response.data);
    } catch (err) {
      console.error('Error fetching order details:', err);
      alert('Failed to load order details');
    }
  };

  const updateOrderStatus = async (orderId, newStatus) => {
    try {
      // Prepare request body as expected by backend
      const requestBody = {
        status: newStatus
      };

      await axios.put(`${API_BASE_URL}/orders/${orderId}/status`, requestBody, {
        headers: {
          'Content-Type': 'application/json'
        }
      });
      
      fetchOrders(); // Refresh the orders list
      alert('Order status updated successfully');
    } catch (err) {
      console.error('Error updating order status:', err);
      console.error('Error response:', err.response);
      
      let errorMessage = 'Failed to update order status';
      if (err.response && err.response.data) {
        errorMessage = err.response.data;
      }
      
      alert(errorMessage);
    }
  };

  const cancelOrder = async (orderId) => {
    if (window.confirm('Are you sure you want to cancel this order?')) {
      try {
        // Prepare request body with user ID as required by backend
        const requestBody = {
          userId: user.userId
        };

        await axios.put(`${API_BASE_URL}/orders/${orderId}/cancel`, requestBody, {
          headers: {
            'Content-Type': 'application/json'
          }
        });
        
        fetchOrders(); // Refresh the orders list
        alert('Order cancelled successfully');
      } catch (err) {
        console.error('Error cancelling order:', err);
        console.error('Error response:', err.response);
        
        let errorMessage = 'Failed to cancel order';
        if (err.response && err.response.data) {
          errorMessage = err.response.data;
        }
        
        alert(errorMessage);
      }
    }
  };

  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  const getStatusColor = (status) => {
    switch (status) {
      case 'PENDING': return '#ffa500';
      case 'CONFIRMED': return '#007bff';
      case 'SHIPPED': return '#17a2b8';
      case 'DELIVERED': return '#28a745';
      case 'CANCELLED': return '#dc3545';
      default: return '#6c757d';
    }
  };

  if (loading) {
    return (
      <div className="orders-container">
        <div className="loading">Loading orders...</div>
      </div>
    );
  }

  return (
    <div className="orders-container">
      <div className="orders-header">
        <h2>{user.role === 'ADMIN' ? 'All Orders' : 'My Orders'}</h2>
        <p>Welcome, {user.firstName}!</p>
      </div>

      {error && (
        <div className="error-message">
          {error}
        </div>
      )}

      {orders.length === 0 ? (
        <div className="no-orders">
          <p>{user.role === 'ADMIN' ? 'No orders found in the system.' : 'You haven\'t placed any orders yet.'}</p>
        </div>
      ) : (
        <div className="orders-list">
          {orders.map(order => (
            <div key={order.orderId} className="order-card">
              <div className="order-header">
                <div className="order-info">
                  <h3>Order #{order.orderId}</h3>
                  <p className="order-date">{formatDate(order.orderDate)}</p>
                  {user.role === 'ADMIN' && (
                    <p className="customer-info">
                      Customer: {users[order.userId] 
                        ? `${users[order.userId].firstName} ${users[order.userId].lastName}` 
                        : `User ID: ${order.userId}`}
                    </p>
                  )}
                </div>
                <div className="order-status">
                  <span 
                    className="status-badge" 
                    style={{ backgroundColor: getStatusColor(order.status) }}
                  >
                    {order.status}
                  </span>
                </div>
              </div>
              
              <div className="order-details">
                <p className="total-amount">Total: ${order.totalAmount}</p>
                <p className="payment-status">Payment: {order.paymentStatus || 'Pending'}</p>
              </div>

              <div className="order-actions">
                <button 
                  onClick={() => getOrderDetails(order.orderId)}
                  className="btn btn-primary"
                >
                  View Details
                </button>
                
                {user.role === 'ADMIN' && (
                  <div className="admin-actions">
                    <select 
                      onChange={(e) => updateOrderStatus(order.orderId, e.target.value)}
                      defaultValue=""
                      className="status-select"
                    >
                      <option value="" disabled>Update Status</option>
                      <option value="CONFIRMED">Confirmed</option>
                      <option value="SHIPPED">Shipped</option>
                      <option value="DELIVERED">Delivered</option>
                      <option value="CANCELLED">Cancelled</option>
                    </select>
                  </div>
                )}
                
                {(order.status === 'PENDING' || order.status === 'CONFIRMED') && (
                  <button 
                    onClick={() => cancelOrder(order.orderId)}
                    className="btn btn-danger"
                  >
                    Cancel Order
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Order Details Modal */}
      {selectedOrder && (
        <div className="modal-overlay" onClick={() => setSelectedOrder(null)}>
          <div className="modal-content" onClick={e => e.stopPropagation()}>
            <div className="modal-header">
              <h3>Order Details - #{selectedOrder.order?.orderId}</h3>
              <button 
                onClick={() => setSelectedOrder(null)}
                className="close-btn"
              >
                ✕
              </button>
            </div>
            
            <div className="modal-body">
              <div className="order-info-section">
                <h4>Order Information</h4>
                <p><strong>Date:</strong> {formatDate(selectedOrder.order?.orderDate)}</p>
                <p><strong>Status:</strong> {selectedOrder.order?.status}</p>
                <p><strong>Total Amount:</strong> ${selectedOrder.order?.totalAmount}</p>
                <p><strong>Payment Status:</strong> {selectedOrder.order?.paymentStatus || 'Pending'}</p>
                {selectedOrder.order?.paymentMethod && (
                  <p><strong>Payment Method:</strong> {selectedOrder.order.paymentMethod}</p>
                )}
                {user.role === 'ADMIN' && selectedOrder.order?.userId && (
                  <p><strong>Customer:</strong> {users[selectedOrder.order.userId] 
                    ? `${users[selectedOrder.order.userId].firstName} ${users[selectedOrder.order.userId].lastName} (${users[selectedOrder.order.userId].email})` 
                    : `User ID: ${selectedOrder.order.userId}`}
                  </p>
                )}
              </div>

              <div className="order-items-section">
                <h4>Order Items</h4>
                {selectedOrder.orderItems && selectedOrder.orderItems.length > 0 ? (
                  <div className="order-items-list">
                    {selectedOrder.orderItems.map(item => {
                      const product = products[item.productId];
                      return (
                        <div key={item.orderItemId} className="order-item">
                          <div className="item-info">
                            <p><strong>Product:</strong> {product ? product.name : `Product ID: ${item.productId}`}</p>
                            {product && product.description && (
                              <p className="product-description">{product.description}</p>
                            )}
                            <p><strong>Quantity:</strong> {item.quantity}</p>
                            <p><strong>Unit Price:</strong> ${item.unitPrice}</p>
                            <p><strong>Total:</strong> ${item.totalPrice}</p>
                          </div>
                        </div>
                      );
                    })}
                  </div>
                ) : (
                  <p>No items found for this order.</p>
                )}
              </div>

              {selectedOrder.order?.shippingAddress && (
                <div className="shipping-section">
                  <h4>Shipping Address</h4>
                  <p>{selectedOrder.order.shippingAddress}</p>
                </div>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default Orders;