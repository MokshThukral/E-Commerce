import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useCart } from '../context/CartContext';
import './Header.css';

const Header = ({ user, onLogout }) => {
  const navigate = useNavigate();
  const { getCartItemsCount, setIsCartOpen } = useCart();

  const handleLogout = () => {
    onLogout();
    navigate('/');
  };

  return (
    <header className="header">
      <div className="header-container">
        <Link to="/" className="logo">
          <h1>ECommerce Store</h1>
        </Link>
        
        <nav className="nav">
          <Link to="/" className="nav-link">Home</Link>
          <Link to="/products" className="nav-link">Products</Link>
          
          {user ? (
            <>
              <Link to="/orders" className="nav-link">My Orders</Link>
              {user.role === 'CUSTOMER' && (
                <button 
                  onClick={() => setIsCartOpen(true)} 
                  className="cart-btn"
                >
                  🛒 Cart ({getCartItemsCount()})
                </button>
              )}
              {user.role === 'ADMIN' && (
                <>
                  <Link to="/products/add" className="nav-link">Add Product</Link>
                  <Link to="/admin/customers" className="nav-link">Customers</Link>
                  <Link to="/admin/register" className="nav-link">Register Admin</Link>
                  <Link to="/admin" className="nav-link">Admin Panel</Link>
                </>
              )}
              <div className="user-menu">
                <span className="welcome-text">
                  Welcome, {user.firstName} ({user.role})
                </span>
                <Link to="/profile" className="nav-link">Profile</Link>
                <button onClick={handleLogout} className="logout-btn">
                  Logout
                </button>
              </div>
            </>
          ) : (
            <div className="auth-links">
              <Link to="/login" className="nav-link">Login</Link>
              <Link to="/register" className="nav-link register-link">Register</Link>
            </div>
          )}
        </nav>
      </div>
    </header>
  );
};

export default Header;