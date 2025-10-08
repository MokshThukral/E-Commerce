-- Ecommerce Database Schema
-- MySQL database setup script

-- Create database
CREATE DATABASE IF NOT EXISTS ecommerce_db;
USE ecommerce_db;

-- Create Users table
CREATE TABLE users (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone_number VARCHAR(20),
    address TEXT,
    city VARCHAR(50),
    state VARCHAR(50),
    zip_code VARCHAR(10),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    role ENUM('CUSTOMER', 'ADMIN') DEFAULT 'CUSTOMER',
    INDEX idx_email (email),
    INDEX idx_active (is_active),
    INDEX idx_role (role)
);

-- Create Categories table
CREATE TABLE categories (
    category_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    INDEX idx_name (name),
    INDEX idx_active (is_active)
);

-- Create Products table
CREATE TABLE products (
    product_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL,
    stock_quantity INT NOT NULL DEFAULT 0,
    image_url VARCHAR(500),
    category_id BIGINT,
    brand VARCHAR(100),
    sku VARCHAR(50) UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (category_id) REFERENCES categories(category_id),
    INDEX idx_name (name),
    INDEX idx_category (category_id),
    INDEX idx_brand (brand),
    INDEX idx_sku (sku),
    INDEX idx_active (is_active),
    INDEX idx_price (price)
);

-- Create Orders table
CREATE TABLE orders (
    order_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    shipping_address TEXT,
    billing_address TEXT,
    payment_method VARCHAR(50),
    payment_status VARCHAR(20) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_payment_status (payment_status),
    INDEX idx_order_date (order_date)
);

-- Create Order Items table
CREATE TABLE order_items (
    order_item_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    total_price DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id),
    INDEX idx_order_id (order_id),
    INDEX idx_product_id (product_id)
);

-- Insert sample categories
INSERT INTO categories (name, description) VALUES
('Electronics', 'Electronic devices and gadgets'),
('Clothing', 'Fashion and apparel'),
('Books', 'Books and educational materials'),
('Sports', 'Sports equipment and accessories'),
('Home & Garden', 'Home improvement and gardening supplies');

-- Insert sample products
INSERT INTO products (name, description, price, stock_quantity, category_id, brand, sku) VALUES
('Smartphone X1', 'Latest smartphone with advanced features', 699.99, 50, 1, 'TechBrand', 'PHONE-X1-001'),
('Laptop Pro 15', 'High-performance laptop for professionals', 1299.99, 30, 1, 'CompuBrand', 'LAPTOP-PRO-15'),
('Cotton T-Shirt', 'Comfortable cotton t-shirt', 19.99, 100, 2, 'FashionCorp', 'TSHIRT-COT-001'),
('Running Shoes', 'Professional running shoes', 89.99, 75, 4, 'SportMax', 'SHOES-RUN-001'),
('Java Programming Book', 'Complete guide to Java programming', 45.99, 25, 3, 'TechBooks', 'BOOK-JAVA-001');

-- Insert sample users
INSERT INTO users (first_name, last_name, email, password, phone_number, city, state, role, is_active) VALUES
('John', 'Doe', 'john.doe@email.com', 'password123', '555-0101', 'New York', 'NY', 'CUSTOMER', TRUE),
('Jane', 'Smith', 'jane.smith@email.com', 'password456', '555-0102', 'Los Angeles', 'CA', 'CUSTOMER', TRUE),
('Mike', 'Johnson', 'mike.johnson@email.com', 'password789', '555-0103', 'Chicago', 'IL', 'CUSTOMER', TRUE),
('Admin', 'User', 'admin@ecommerce.com', 'admin123', '555-0000', 'System', 'Admin', 'ADMIN', TRUE);

-- Insert sample orders
INSERT INTO orders (user_id, total_amount, status, shipping_address, payment_method, payment_status) VALUES
(1, 719.98, 'DELIVERED', '123 Main St, New York, NY 10001', 'Credit Card', 'COMPLETED'),
(1, 1299.99, 'SHIPPED', '123 Main St, New York, NY 10001', 'Credit Card', 'COMPLETED'),
(1, 45.99, 'PENDING', '123 Main St, New York, NY 10001', 'Credit Card', 'PENDING'),
(2, 175.96, 'PENDING', '456 Oak Ave, Los Angeles, CA 90210', 'PayPal', 'PENDING'),
(3, 89.99, 'CONFIRMED', '789 Pine St, Chicago, IL 60601', 'Credit Card', 'COMPLETED');

-- Insert sample order items
INSERT INTO order_items (order_id, product_id, quantity, unit_price, total_price) VALUES
-- Order 1 items (John Doe - DELIVERED)
(1, 1, 1, 699.99, 699.99),  -- Smartphone X1
(1, 3, 1, 19.99, 19.99),    -- Cotton T-Shirt

-- Order 2 items (John Doe - SHIPPED)
(2, 2, 1, 1299.99, 1299.99), -- Laptop Pro 15

-- Order 3 items (John Doe - PENDING)
(3, 5, 1, 45.99, 45.99),     -- Java Programming Book

-- Order 4 items (Jane Smith - PENDING)
(4, 3, 2, 19.99, 39.98),     -- Cotton T-Shirt x2
(4, 4, 1, 89.99, 89.99),     -- Running Shoes
(4, 5, 1, 45.99, 45.99),     -- Java Programming Book

-- Order 5 items (Mike Johnson - CONFIRMED)
(5, 4, 1, 89.99, 89.99);     -- Running Shoes

-- Create indexes for better performance
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_orders_user ON orders(user_id);
CREATE INDEX idx_order_items_order ON order_items(order_id);

-- Show table structure
DESCRIBE users;
DESCRIBE categories;
DESCRIBE products;
DESCRIBE orders;
DESCRIBE order_items;