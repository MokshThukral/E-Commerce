import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import axios from 'axios';
import './Home.css';

const API_BASE_URL = 'http://localhost:8080/api';

const Home = ({ user }) => {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchProducts();
  }, []);

  const fetchProducts = async () => {
    try {
      const response = await axios.get(`${API_BASE_URL}/products`);
      // Show only first 6 products on home page
      setProducts(response.data.slice(0, 6));
    } catch (err) {
      setError('Failed to fetch products');
      console.error('Error fetching products:', err);
    } finally {
      setLoading(false);
    }
  };

  if (loading) return <div className="loading">Loading...</div>;

  return (
    <div className="home">
      <section className="hero">
        <div className="hero-content">
          <h1>Welcome to ECommerce Store</h1>
          <p>Discover amazing products at great prices</p>
          {!user ? (
            <div className="hero-actions">
              <Link to="/login" className="btn btn-primary">Login</Link>
              <Link to="/register" className="btn btn-secondary">Register</Link>
            </div>
          ) : (
            <div className="hero-actions">
              <p className="welcome-message">
                Welcome back, {user.firstName}! 
                {user.role === 'ADMIN' && ' (Administrator)'}
              </p>
              <Link to="/products" className="btn btn-primary">Browse Products</Link>
            </div>
          )}
        </div>
      </section>

      <section className="featured-products">
        <h2>Featured Products</h2>
        {error && <div className="error">{error}</div>}
        
        <div className="products-grid">
          {products.map(product => (
            <div key={product.productId} className="product-card">
              <div className="product-info">
                <h3>{product.name}</h3>
                <p className="product-description">{product.description}</p>
                <p className="product-price">${product.price}</p>
                <p className="product-stock">Stock: {product.stockQuantity}</p>
                <p className="product-category">Category: {product.categoryId}</p>
              </div>
            </div>
          ))}
        </div>

        <div className="view-all">
          <Link to="/products" className="btn btn-outline">View All Products</Link>
        </div>
      </section>

      {user && user.role === 'ADMIN' && (
        <section className="admin-quick-actions">
          <h2>Admin Quick Actions</h2>
          <div className="admin-actions">
            <Link to="/products/add" className="btn btn-primary">Add Product</Link>
            <Link to="/admin" className="btn btn-secondary">Admin Dashboard</Link>
          </div>
        </section>
      )}
    </div>
  );
};

export default Home;