import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './CustomerManagement.css';

const API_BASE_URL = 'http://localhost:8080/api';

const CustomerManagement = ({ user }) => {
  const [customers, setCustomers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedCustomer, setSelectedCustomer] = useState(null);
  const [sortBy, setSortBy] = useState('firstName');
  const [sortOrder, setSortOrder] = useState('asc');

  // Only allow access if user is admin
  if (!user || user.role !== 'ADMIN') {
    return (
      <div className="customer-management-container">
        <div className="access-denied">
          <h2>Access Denied</h2>
          <p>Only administrators can access this page.</p>
        </div>
      </div>
    );
  }

  useEffect(() => {
    fetchCustomers();
  }, []);

  const fetchCustomers = async () => {
    try {
      setLoading(true);
      const response = await axios.get(`${API_BASE_URL}/users/all`);
      console.log('Fetched users:', response.data);
      
      // Filter only customers (exclude admins)
      const customerUsers = response.data.filter(userData => userData.role === 'CUSTOMER');
      console.log('Filtered customers:', customerUsers);
      
      // Debug: Check isActive values
      customerUsers.forEach(customer => {
        console.log(`Customer ${customer.firstName} ${customer.lastName} - isActive:`, customer.isActive, typeof customer.isActive);
      });
      
      setCustomers(customerUsers);
      setError('');
    } catch (err) {
      console.error('Error fetching customers:', err);
      setError('Failed to load customers. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const getCustomerOrders = async (customerId) => {
    try {
      const response = await axios.get(`${API_BASE_URL}/orders/user/${customerId}`);
      return response.data;
    } catch (err) {
      console.error('Error fetching customer orders:', err);
      return [];
    }
  };

  const viewCustomerDetails = async (customer) => {
    try {
      // Get customer's orders
      const orders = await getCustomerOrders(customer.userId);
      setSelectedCustomer({
        ...customer,
        orders: orders
      });
    } catch (err) {
      console.error('Error getting customer details:', err);
      setSelectedCustomer(customer);
    }
  };

  const toggleCustomerStatus = async (customerId, currentStatus) => {
    if (window.confirm(`Are you sure you want to ${currentStatus ? 'deactivate' : 'activate'} this customer?`)) {
      try {
        // Find the customer to get their current data
        const customer = customers.find(c => c.userId === customerId);
        if (!customer) {
          alert('Customer not found');
          return;
        }

        // Update the customer with the new status
        const updatedCustomer = {
          ...customer,
          isActive: !currentStatus
        };

        await axios.put(`${API_BASE_URL}/users/${customerId}`, updatedCustomer, {
          headers: {
            'Content-Type': 'application/json'
          }
        });
        
        // Refresh customers list
        fetchCustomers();
        alert(`Customer ${currentStatus ? 'deactivated' : 'activated'} successfully`);
      } catch (err) {
        console.error('Error updating customer status:', err);
        console.error('Error response:', err.response);
        
        let errorMessage = 'Failed to update customer status';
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
      day: 'numeric'
    });
  };

  const filteredCustomers = customers.filter(customer => 
    customer.firstName.toLowerCase().includes(searchTerm.toLowerCase()) ||
    customer.lastName.toLowerCase().includes(searchTerm.toLowerCase()) ||
    customer.email.toLowerCase().includes(searchTerm.toLowerCase()) ||
    (customer.city && customer.city.toLowerCase().includes(searchTerm.toLowerCase()))
  );

  const sortedCustomers = [...filteredCustomers].sort((a, b) => {
    const aValue = a[sortBy] || '';
    const bValue = b[sortBy] || '';
    
    if (sortOrder === 'asc') {
      return aValue.toString().localeCompare(bValue.toString());
    } else {
      return bValue.toString().localeCompare(aValue.toString());
    }
  });

  const handleSort = (field) => {
    if (sortBy === field) {
      setSortOrder(sortOrder === 'asc' ? 'desc' : 'asc');
    } else {
      setSortBy(field);
      setSortOrder('asc');
    }
  };

  if (loading) {
    return (
      <div className="customer-management-container">
        <div className="loading">Loading customers...</div>
      </div>
    );
  }

  return (
    <div className="customer-management-container">
      <div className="customers-header">
        <h2>Customer Management</h2>
        <p>Manage all registered customers</p>
      </div>

      {error && (
        <div className="error-message">
          {error}
        </div>
      )}

      <div className="customers-controls">
        <div className="search-section">
          <input
            type="text"
            placeholder="Search customers by name, email, or city..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="search-input"
          />
        </div>
        
        <div className="sort-section">
          <label>Sort by:</label>
          <select 
            value={`${sortBy}-${sortOrder}`}
            onChange={(e) => {
              const [field, order] = e.target.value.split('-');
              setSortBy(field);
              setSortOrder(order);
            }}
            className="sort-select"
          >
            <option value="firstName-asc">First Name (A-Z)</option>
            <option value="firstName-desc">First Name (Z-A)</option>
            <option value="lastName-asc">Last Name (A-Z)</option>
            <option value="lastName-desc">Last Name (Z-A)</option>
            <option value="email-asc">Email (A-Z)</option>
            <option value="email-desc">Email (Z-A)</option>
            <option value="createdAt-desc">Newest First</option>
            <option value="createdAt-asc">Oldest First</option>
          </select>
        </div>
      </div>

      <div className="customers-stats">
        <div className="stat-card">
          <h3>{customers.length}</h3>
          <p>Total Customers</p>
        </div>
        <div className="stat-card">
          <h3>{customers.filter(c => c.isActive).length}</h3>
          <p>Active Customers</p>
        </div>
        <div className="stat-card">
          <h3>{filteredCustomers.length}</h3>
          <p>Search Results</p>
        </div>
      </div>

      {sortedCustomers.length === 0 ? (
        <div className="no-customers">
          <p>{searchTerm ? 'No customers found matching your search.' : 'No customers registered yet.'}</p>
        </div>
      ) : (
        <div className="customers-table-container">
          <table className="customers-table">
            <thead>
              <tr>
                <th onClick={() => handleSort('firstName')}>
                  Name {sortBy === 'firstName' && (sortOrder === 'asc' ? '↑' : '↓')}
                </th>
                <th onClick={() => handleSort('email')}>
                  Email {sortBy === 'email' && (sortOrder === 'asc' ? '↑' : '↓')}
                </th>
                <th>Phone</th>
                <th>Location</th>
                <th onClick={() => handleSort('createdAt')}>
                  Joined {sortBy === 'createdAt' && (sortOrder === 'asc' ? '↑' : '↓')}
                </th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {sortedCustomers.map(customer => (
                <tr key={customer.userId} className={!customer.isActive ? 'inactive-customer' : ''}>
                  <td>
                    <div className="customer-name">
                      <strong>{customer.firstName} {customer.lastName}</strong>
                    </div>
                  </td>
                  <td>{customer.email}</td>
                  <td>{customer.phoneNumber || 'N/A'}</td>
                  <td>
                    {customer.city && customer.state 
                      ? `${customer.city}, ${customer.state}` 
                      : customer.city || customer.state || 'N/A'}
                  </td>
                  <td>{formatDate(customer.createdAt)}</td>
                  <td>
                    <span className={`status-badge ${customer.isActive ? 'active' : 'inactive'}`}>
                      {customer.isActive ? 'Active' : 'Inactive'}
                    </span>
                  </td>
                  <td>
                    <div className="action-buttons">
                      <button 
                        onClick={() => viewCustomerDetails(customer)}
                        className="btn btn-primary btn-sm"
                      >
                        View Details
                      </button>
                      <button 
                        onClick={() => toggleCustomerStatus(customer.userId, customer.isActive)}
                        className={`btn btn-sm ${customer.isActive ? 'btn-warning' : 'btn-success'}`}
                      >
                        {customer.isActive ? 'Deactivate' : 'Activate'}
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Customer Details Modal */}
      {selectedCustomer && (
        <div className="modal-overlay" onClick={() => setSelectedCustomer(null)}>
          <div className="modal-content" onClick={e => e.stopPropagation()}>
            <div className="modal-header">
              <h3>Customer Details - {selectedCustomer.firstName} {selectedCustomer.lastName}</h3>
              <button 
                onClick={() => setSelectedCustomer(null)}
                className="close-btn"
              >
                ✕
              </button>
            </div>
            
            <div className="modal-body">
              <div className="customer-info-section">
                <h4>Personal Information</h4>
                <div className="info-grid">
                  <div className="info-item">
                    <strong>Name:</strong> {selectedCustomer.firstName} {selectedCustomer.lastName}
                  </div>
                  <div className="info-item">
                    <strong>Email:</strong> {selectedCustomer.email}
                  </div>
                  <div className="info-item">
                    <strong>Phone:</strong> {selectedCustomer.phoneNumber || 'Not provided'}
                  </div>
                  <div className="info-item">
                    <strong>Status:</strong> 
                    <span className={`status-badge ${selectedCustomer.isActive ? 'active' : 'inactive'}`}>
                      {selectedCustomer.isActive ? 'Active' : 'Inactive'}
                    </span>
                  </div>
                  <div className="info-item">
                    <strong>Joined:</strong> {formatDate(selectedCustomer.createdAt)}
                  </div>
                  <div className="info-item">
                    <strong>Last Updated:</strong> {formatDate(selectedCustomer.updatedAt)}
                  </div>
                </div>
              </div>

              {(selectedCustomer.address || selectedCustomer.city || selectedCustomer.state || selectedCustomer.zipCode) && (
                <div className="address-section">
                  <h4>Address Information</h4>
                  <div className="address-details">
                    {selectedCustomer.address && <p>{selectedCustomer.address}</p>}
                    <p>
                      {selectedCustomer.city && selectedCustomer.city}
                      {selectedCustomer.city && selectedCustomer.state && ', '}
                      {selectedCustomer.state && selectedCustomer.state}
                      {selectedCustomer.zipCode && ` ${selectedCustomer.zipCode}`}
                    </p>
                  </div>
                </div>
              )}

              <div className="orders-section">
                <h4>Order History</h4>
                {selectedCustomer.orders && selectedCustomer.orders.length > 0 ? (
                  <div className="orders-summary">
                    <p><strong>Total Orders:</strong> {selectedCustomer.orders.length}</p>
                    <div className="recent-orders">
                      {selectedCustomer.orders.slice(0, 5).map(order => (
                        <div key={order.orderId} className="order-summary">
                          <span>Order #{order.orderId}</span>
                          <span>${order.totalAmount}</span>
                          <span className={`status ${order.status.toLowerCase()}`}>{order.status}</span>
                          <span>{formatDate(order.orderDate)}</span>
                        </div>
                      ))}
                      {selectedCustomer.orders.length > 5 && (
                        <p>... and {selectedCustomer.orders.length - 5} more orders</p>
                      )}
                    </div>
                  </div>
                ) : (
                  <p>No orders found for this customer.</p>
                )}
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default CustomerManagement;