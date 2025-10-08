import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import axios from 'axios';
import ProductDetails from './ProductDetails';
import { useCart } from '../context/CartContext';
import './Products.css';

const API_BASE_URL = 'http://localhost:8080/api';

const Products = ({ user }) => {
  const [products, setProducts] = useState([]);
  const [allProducts, setAllProducts] = useState([]); // Store all products for category filtering
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [searchTerm, setSearchTerm] = useState('');
  const [searchType, setSearchType] = useState('text'); // 'text' or 'id'
  const [categoryFilter, setCategoryFilter] = useState('');
  const [selectedProduct, setSelectedProduct] = useState(null);
  const [showProductDetails, setShowProductDetails] = useState(false);
  
  const { addToCart } = useCart();

  useEffect(() => {
    fetchProducts();
  }, []);

  const fetchProducts = async () => {
    try {
      setLoading(true);
      const response = await axios.get(`${API_BASE_URL}/products`);
      setProducts(response.data);
      setAllProducts(response.data); // Store all products
      setError('');
    } catch (err) {
      setError('Failed to fetch products');
      console.error('Error fetching products:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = async (e) => {
    e.preventDefault();
    if (!searchTerm.trim()) {
      setProducts(allProducts);
      setCategoryFilter(''); // Clear category filter when showing all
      return;
    }

    try {
      setLoading(true);
      console.log('=== FRONTEND SEARCH DEBUG ===');
      console.log('Search term:', searchTerm);
      console.log('Search type:', searchType);
      
      let searchUrl;
      if (searchType === 'id') {
        // Direct product ID search
        const productId = searchTerm.trim();
        if (!/^\d+$/.test(productId)) {
          setError('Product ID must be a number');
          setLoading(false);
          return;
        }
        searchUrl = `${API_BASE_URL}/products/${productId}`;
        console.log('ID Search URL:', searchUrl);
        
        try {
          const response = await axios.get(searchUrl);
          console.log('ID Search Response:', response.data);
          setProducts([response.data]); // Wrap single product in array
        } catch (err) {
          if (err.response && err.response.status === 404) {
            setProducts([]); // No product found with this ID
            setError('No product found with ID: ' + productId);
          } else {
            throw err;
          }
        }
      } else {
        // Text search by name/description
        const encodedQuery = encodeURIComponent(searchTerm.trim());
        searchUrl = `${API_BASE_URL}/products/search?query=${encodedQuery}`;
        console.log('Text Search URL:', searchUrl);
        
        const response = await axios.get(searchUrl);
        console.log('Text Search Response:', response.data);
        setProducts(response.data);
      }
      
      setCategoryFilter(''); // Clear category filter when searching
      if (searchType === 'text') {
        setError(''); // Only clear error for text search, ID search handles its own errors
      }
      console.log('=== END FRONTEND SEARCH DEBUG ===');
      
    } catch (err) {
      setError('Search failed');
      console.error('Error searching products:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleCategoryFilter = async (categoryId) => {
    setCategoryFilter(categoryId);
    setSearchTerm(''); // Clear search when filtering by category
    
    if (!categoryId) {
      setProducts(allProducts);
      return;
    }

    try {
      setLoading(true);
      const response = await axios.get(`${API_BASE_URL}/products/category/${categoryId}`);
      setProducts(response.data);
      setError('');
    } catch (err) {
      setError('Failed to filter by category');
      console.error('Error filtering by category:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleViewProduct = async (productId) => {
    if (!user) {
      alert('Please login to view product details');
      return;
    }

    try {
      const response = await axios.get(`${API_BASE_URL}/products/${productId}`);
      setSelectedProduct(response.data);
      setShowProductDetails(true);
    } catch (err) {
      alert('Failed to fetch product details');
      console.error('Error fetching product details:', err);
    }
  };

  const handleAddToCart = (product) => {
    if (!user) {
      alert('Please login to add items to cart');
      return;
    }

    if (user.role !== 'CUSTOMER') {
      alert('Only customers can add items to cart');
      return;
    }

    if (product.stockQuantity <= 0) {
      alert('This product is out of stock');
      return;
    }

    addToCart(product);
    alert(`${product.name} added to cart!`);
  };

  const handleDelete = async (productId) => {
    if (!user || user.role !== 'ADMIN') {
      alert('Admin login required to delete products!');
      return;
    }

    if (!window.confirm('Are you sure you want to delete this product?')) {
      return;
    }

    try {
      await axios.delete(`${API_BASE_URL}/products/${productId}`);
      setProducts(products.filter(product => product.productId !== productId));
      alert('Product deleted successfully!');
    } catch (err) {
      alert('Failed to delete product');
      console.error('Error deleting product:', err);
    }
  };

  const clearFilters = () => {
    setSearchTerm('');
    setSearchType('text');
    setCategoryFilter('');
    setProducts(allProducts); // Reset to all products
    setError(''); // Clear any error messages
  };

  // Get unique categories from all products (not just filtered ones)
  const uniqueCategories = [...new Set(allProducts.map(p => p.categoryId).filter(c => c !== null && c !== undefined))];

  if (loading) return <div className="loading">Loading...</div>;

  return (
    <div className="products-page">
      <div className="products-header">
        <h1>Products</h1>
        
        {user && user.role === 'ADMIN' && (
          <Link to="/products/add" className="btn btn-primary">
            Add New Product
          </Link>
        )}
      </div>

      <div className="filters-section">
        <div className="search-section">
          <form onSubmit={handleSearch} className="search-form">
            <div className="search-type-selector">
              <label htmlFor="search-type">Search by:</label>
              <select
                id="search-type"
                value={searchType}
                onChange={(e) => setSearchType(e.target.value)}
                className="search-type-dropdown"
              >
                <option value="text">Name/Description</option>
                <option value="id">Product ID</option>
              </select>
            </div>
            <input
              type="text"
              placeholder={searchType === 'id' ? "Enter product ID (e.g., 1, 2, 3...)" : "Enter product name or description..."}
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="search-input"
            />
            <button type="submit" className="btn btn-secondary">Search</button>
          </form>
          <div className="search-help">
            <small>
              💡 Tip: {searchType === 'id' 
                ? 'Enter the exact product ID number to find a specific product' 
                : 'Enter product name or description keywords to search'}
            </small>
          </div>
        </div>

        <div className="category-section">
          <label htmlFor="category-filter">Filter by Category:</label>
          <select
            id="category-filter"
            value={categoryFilter}
            onChange={(e) => handleCategoryFilter(e.target.value)}
            className="category-filter"
          >
            <option value="">All Categories</option>
            {uniqueCategories.map(categoryId => (
              <option key={categoryId} value={categoryId}>
                Category {categoryId}
              </option>
            ))}
          </select>
        </div>

        <button 
          onClick={clearFilters}
          className="btn btn-outline clear-filters"
        >
          Clear All Filters
        </button>
      </div>

      {error && <div className="error">{error}</div>}

      {products.length === 0 ? (
        <div className="no-products">
          <p>No products found.</p>
          {user && user.role === 'ADMIN' && (
            <Link to="/products/add" className="btn btn-primary">
              Add First Product
            </Link>
          )}
        </div>
      ) : (
        <>
          <div className="products-count">
            Showing {products.length} product{products.length !== 1 ? 's' : ''}
            {searchTerm && (
              <>
                {searchType === 'id' 
                  ? ` for Product ID "${searchTerm}"`
                  : ` for "${searchTerm}"`
                }
              </>
            )}
            {categoryFilter && ` in Category ${categoryFilter}`}
          </div>
          
          <div className="products-grid">
            {products.map(product => (
              <div key={product.productId} className="product-card">
                <div className="product-info">
                  <div className="product-id">ID: {product.productId}</div>
                  <h3>{product.name}</h3>
                  <p className="product-description">{product.description}</p>
                  <p className="product-price">${product.price}</p>
                  <p className="product-stock">
                    Stock: {product.stockQuantity}
                    {product.stockQuantity < 10 && product.stockQuantity > 0 && (
                      <span className="low-stock"> (Low Stock)</span>
                    )}
                  </p>
                  {product.categoryId && (
                    <p className="product-category">Category: {product.categoryId}</p>
                  )}
                  
                  <div className="product-actions">
                    <button 
                      onClick={() => handleViewProduct(product.productId)}
                      className="btn btn-small btn-info"
                    >
                      View Details
                    </button>
                    
                    {user && user.role === 'ADMIN' && (
                      <div className="admin-actions">
                        <Link 
                          to={`/products/edit/${product.productId}`}
                          className="btn btn-small btn-secondary"
                        >
                          Edit
                        </Link>
                        <button 
                          onClick={() => handleDelete(product.productId)}
                          className="btn btn-small btn-danger"
                        >
                          Delete
                        </button>
                      </div>
                    )}

                    {user && user.role === 'CUSTOMER' && product.stockQuantity > 0 && (
                      <button 
                        onClick={() => handleAddToCart(product)}
                        className="btn btn-small btn-primary"
                      >
                        🛒 Add to Cart
                      </button>
                    )}

                    {user && user.role === 'CUSTOMER' && product.stockQuantity === 0 && (
                      <div className="out-of-stock">
                        Out of Stock
                      </div>
                    )}

                    {!user && (
                      <div className="login-required">
                        <p>
                          <Link to="/login">Login</Link> to purchase
                        </p>
                      </div>
                    )}
                  </div>
                </div>
              </div>
            ))}
          </div>
        </>
      )}

      {/* Admin Access Control Messages */}
      {!user && (
        <div className="access-note info">
          <p><strong>Note:</strong> Login as Admin to add, edit, or delete products.</p>
        </div>
      )}

      {user && user.role !== 'ADMIN' && (
        <div className="access-note warning">
          <p><strong>Admin login required</strong> to manage products (add, edit, delete).</p>
        </div>
      )}

      {/* Product Details Modal */}
      {showProductDetails && selectedProduct && (
        <ProductDetails
          product={selectedProduct}
          onClose={() => setShowProductDetails(false)}
          user={user}
        />
      )}
    </div>
  );
};

export default Products;