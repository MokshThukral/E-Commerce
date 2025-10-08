import React, { useState, useEffect } from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import Header from './components/Header';
import Home from './components/Home';
import Login from './components/Login';
import Register from './components/Register';
import Profile from './components/Profile';
import Products from './components/Products';
import ProductForm from './components/ProductForm';
import Orders from './components/Orders';
import AdminPanel from './components/AdminPanel';
import AdminRegister from './components/AdminRegister';
import CustomerManagement from './components/CustomerManagement';
import Cart from './components/Cart';
import { CartProvider } from './context/CartContext';
import './App.css';

const App = () => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    // Check if user is logged in (from localStorage)
    const savedUser = localStorage.getItem('user');
    if (savedUser) {
      setUser(JSON.parse(savedUser));
    }
    setLoading(false);
  }, []);

  const handleLogin = (userData) => {
    setUser(userData);
    localStorage.setItem('user', JSON.stringify(userData));
  };

  const handleLogout = () => {
    setUser(null);
    localStorage.removeItem('user');
  };

  if (loading) {
    return <div className="loading">Loading...</div>;
  }

  return (
    <CartProvider>
      <Router>
        <div className="App">
          <Header user={user} onLogout={handleLogout} />
          <main className="main-content">
            <Routes>
              <Route path="/" element={<Home user={user} />} />
              <Route 
                path="/login" 
                element={user ? <Navigate to="/" /> : <Login onLogin={handleLogin} />} 
              />
              <Route 
                path="/register" 
                element={user ? <Navigate to="/" /> : <Register onLogin={handleLogin} />} 
              />
              <Route 
                path="/profile" 
                element={user ? <Profile user={user} setUser={setUser} /> : <Navigate to="/login" />} 
              />
              <Route path="/products" element={<Products user={user} />} />
              <Route 
                path="/products/add" 
                element={user && user.role === 'ADMIN' ? <ProductForm /> : <Navigate to="/" />} 
              />
              <Route 
                path="/products/edit/:id" 
                element={user && user.role === 'ADMIN' ? <ProductForm /> : <Navigate to="/" />} 
              />
              <Route 
                path="/orders" 
                element={user ? <Orders user={user} /> : <Navigate to="/login" />} 
              />
              <Route 
                path="/admin" 
                element={user && user.role === 'ADMIN' ? <AdminPanel /> : <Navigate to="/" />} 
              />
              <Route 
                path="/admin/register" 
                element={user && user.role === 'ADMIN' ? <AdminRegister user={user} /> : <Navigate to="/" />} 
              />
              <Route 
                path="/admin/customers" 
                element={user && user.role === 'ADMIN' ? <CustomerManagement user={user} /> : <Navigate to="/" />} 
              />
            </Routes>
          </main>
          
          {/* Cart Modal */}
          <Cart user={user} />
        </div>
      </Router>
    </CartProvider>
  );
};

export default App;
