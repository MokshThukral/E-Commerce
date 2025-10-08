package com.ecommerce;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

import com.ecommerce.model.Order;
import com.ecommerce.model.OrderItem;
import com.ecommerce.model.Product;
import com.ecommerce.model.User;
import com.ecommerce.service.OrderService;
import com.ecommerce.service.ProductService;
import com.ecommerce.service.UserService;

/**
 * Enhanced Spring Boot application for the ecommerce system
 */
@SpringBootApplication
public class EnhancedEcommerceApp implements CommandLineRunner {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private OrderService orderService;
    
    private static final Scanner SCANNER = new Scanner(System.in);
    private User currentUser = null;
    private static ApplicationContext context;
    
    public static void main(String[] args) {
        context = SpringApplication.run(EnhancedEcommerceApp.class, args);
    }
    
    @Override
    public void run(String... args) throws Exception {
        System.out.println(" Enhanced Ecommerce Application Started");
        System.out.println("==========================================");
        System.out.println("   FULL-FEATURED ECOMMERCE TERMINAL APP");
        System.out.println("==========================================");
        
        try {
            System.out.println("✅ All services loaded successfully!");
            
            // Main menu loop
            showMainMenu();
            
        } catch (RuntimeException e) {
            System.err.println(" Error starting application: " + e.getMessage());
        } finally {
            // Close the context to prevent resource leak
            if (context != null) {
                SpringApplication.exit(context, () -> 0);
            }
        }
    }
    
    private void showMainMenu() {
        while (true) {
            System.out.println("\n" + "=".repeat(40));
            System.out.println("         ECOMMERCE MAIN MENU");
            System.out.println("=".repeat(40));
            
            if (currentUser != null) {
                System.out.println(" Logged in as: " + currentUser.getFirstName() + " " + 
                                 currentUser.getLastName() + " (" + currentUser.getRole() + ")");
            } else {
                System.out.println(" Not logged in");
            }
            
            System.out.println("1.  User Management");
            System.out.println("2.  Product Management");
            System.out.println("3.  Order Management");
            System.out.println("4.  View Reports");
            System.out.println("5.  Exit");
            System.out.print("Choose option (1-5): ");
            
            String choice = SCANNER.nextLine().trim();
            
            switch (choice) {
                case "1":
                    showUserMenu();
                    break;
                case "2":
                    showProductMenu();
                    break;
                case "3":
                    showOrderMenu();
                    break;
                case "4":
                    showReportsMenu();
                    break;
                case "5":
                    System.out.println(" Thank you for using Enhanced Ecommerce App!");
                    return;
                default:
                    System.out.println(" Invalid choice. Please try again.");
            }
        }
    }
    
    private void showUserMenu() {
        while (true) {
            System.out.println("\n" + "=".repeat(35));
            System.out.println("         USER MANAGEMENT");
            System.out.println("=".repeat(35));
            System.out.println("1. Register New Customer");
            System.out.println("2. Register New Admin (Admin)");
            System.out.println("3. Login");
            System.out.println("4. View Profile");
            System.out.println("5. Update Profile");
            System.out.println("6. Logout");
            System.out.println("7. View All Customers (Admin)");
            System.out.println("8. Check Email Availability");
            System.out.println("9. Back to Main Menu");
            System.out.print("Choose option (1-9): ");
            
            String choice = SCANNER.nextLine().trim();
            
            switch (choice) {
                case "1":
                    registerCustomer();
                    break;
                case "2":
                    registerAdmin();
                    break;
                case "3":
                    loginCustomer();
                    break;
                case "4":
                    viewProfile();
                    break;
                case "5":
                    updateProfile();
                    break;
                case "6":
                    logout();
                    break;
                case "7":
                    viewAllCustomers();
                    break;
                case "8":
                    checkEmailAvailability();
                    break;
                case "9":
                    return;
                default:
                    System.out.println(" Invalid choice. Please try again.");
            }
        }
    }
    
    private void showProductMenu() {
        while (true) {
            System.out.println("\n" + "=".repeat(35));
            System.out.println("         PRODUCT MANAGEMENT");
            System.out.println("=".repeat(35));
            System.out.println("1. Add New Product");
            System.out.println("2. View All Products");
            System.out.println("3. Search Products");
            System.out.println("4. Update Product");
            System.out.println("5. Delete Product");
            System.out.println("6. View Product by ID");
            System.out.println("7. Products by Category");
            System.out.println("8. Back to Main Menu");
            System.out.print("Choose option (1-8): ");
            
            String choice = SCANNER.nextLine().trim();
            
            switch (choice) {
                case "1":
                    addProduct();
                    break;
                case "2":
                    viewAllProducts();
                    break;
                case "3":
                    searchProducts();
                    break;
                case "4":
                    updateProduct();
                    break;
                case "5":
                    deleteProduct();
                    break;
                case "6":
                    viewProductById();
                    break;
                case "7":
                    viewProductsByCategory();
                    break;
                case "8":
                    return;
                default:
                    System.out.println(" Invalid choice. Please try again.");
            }
        }
    }
    
    private void showOrderMenu() {
        while (true) {
            System.out.println("\n" + "=".repeat(35));
            System.out.println("         ORDER MANAGEMENT");
            System.out.println("=".repeat(35));
            System.out.println("1. Create New Order");
            System.out.println("2. View My Orders");
            System.out.println("3. View Order Details");
            System.out.println("4. Cancel Order");
            System.out.println("5. Update Order Status (Admin)");
            System.out.println("6. View All Orders (Admin)");
            System.out.println("7. Back to Main Menu");
            System.out.print("Choose option (1-7): ");
            
            String choice = SCANNER.nextLine().trim();
            
            switch (choice) {
                case "1":
                    createOrder();
                    break;
                case "2":
                    viewMyOrders();
                    break;
                case "3":
                    viewOrderDetails();
                    break;
                case "4":
                    cancelOrder();
                    break;
                case "5":
                    updateOrderStatus();
                    break;
                case "6":
                    viewAllOrders();
                    break;
                case "7":
                    return;
                default:
                    System.out.println(" Invalid choice. Please try again.");
            }
        }
    }
    
    private void showReportsMenu() {
        System.out.println("\n" + "=".repeat(35));
        System.out.println("         REPORTS & ANALYTICS");
        System.out.println("=".repeat(35));
        System.out.println("1. Total Users: " + getAllUsersCount());
        System.out.println("2. Total Products: " + getAllProductsCount());
        System.out.println("3. Total Orders: " + getAllOrdersCount());
        System.out.println("4. Recent Activity Summary");
        System.out.println("\nPress Enter to continue...");
        SCANNER.nextLine();
    }
    
    // ==================== USER METHODS ====================
    
    private void registerCustomer() {
        System.out.println("\n Register New Customer");
        System.out.println("-".repeat(25));
        
        try {
            System.out.print("First Name: ");
            String firstName = SCANNER.nextLine().trim();
            
            System.out.print("Last Name: ");
            String lastName = SCANNER.nextLine().trim();
            
            System.out.print("Email: ");
            String email = SCANNER.nextLine().trim();
            
            System.out.print("Password: ");
            String password = SCANNER.nextLine().trim();
            
            System.out.print("Phone: ");
            String phone = SCANNER.nextLine().trim();
            
            System.out.print("Address: ");
            String address = SCANNER.nextLine().trim();
            
            User user = new User(firstName, lastName, email, password);
            user.setPhoneNumber(phone);
            user.setAddress(address);
            User registeredUser = userService.registerUser(user);
            
            if (registeredUser != null) {
                System.out.println(" Registration successful! User ID: " + registeredUser.getUserId());
            } else {
                System.out.println(" Registration failed!");
            }
            
        } catch (Exception e) {
            System.out.println(" Error during registration: " + e.getMessage());
        }
    }
    
    private void registerAdmin() {
        System.out.println("\n Register New Admin");
        System.out.println("-".repeat(22));
        
        // Only admins can create new admins
        if (!isAdmin()) {
            System.out.println(" Access denied! Only admins can register new admins.");
            return;
        }
        
        try {
            System.out.print("First Name: ");
            String firstName = SCANNER.nextLine().trim();
            
            System.out.print("Last Name: ");
            String lastName = SCANNER.nextLine().trim();
            
            System.out.print("Email: ");
            String email = SCANNER.nextLine().trim();
            
            System.out.print("Password: ");
            String password = SCANNER.nextLine().trim();
            
            System.out.print("Phone: ");
            String phone = SCANNER.nextLine().trim();
            
            System.out.print("Address: ");
            String address = SCANNER.nextLine().trim();
            
            User user = new User(firstName, lastName, email, password);
            user.setPhoneNumber(phone);
            user.setAddress(address);
            user.setRole(User.Role.ADMIN); // Set role as ADMIN
            
            User registeredUser = userService.registerUser(user);
            
            if (registeredUser != null) {
                System.out.println(" Admin registration successful! User ID: " + registeredUser.getUserId());
                System.out.println(" New admin has been created with full administrative privileges.");
            } else {
                System.out.println(" Admin registration failed!");
            }
            
        } catch (Exception e) {
            System.out.println(" Error during admin registration: " + e.getMessage());
        }
    }
    
    private void loginCustomer() {
        System.out.println("\n Customer Login");
        System.out.println("-".repeat(15));
        
        try {
            System.out.print("Email: ");
            String email = SCANNER.nextLine().trim();
            
            System.out.print("Password: ");
            String password = SCANNER.nextLine().trim();
            
            User user = userService.authenticateUser(email, password);
            
            if (user != null) {
                currentUser = user;
                System.out.println(" Login successful! Welcome, " + user.getFirstName() + "!");
            } else {
                System.out.println(" Invalid credentials!");
            }
            
        } catch (Exception e) {
            System.out.println(" Error during login: " + e.getMessage());
        }
    }
    
    private void viewProfile() {
        if (currentUser == null) {
            System.out.println(" Please login first!");
            return;
        }
        
        System.out.println("\n Your Profile");
        System.out.println("-".repeat(15));
        System.out.println("ID: " + currentUser.getUserId());
        System.out.println("Name: " + currentUser.getFirstName() + " " + currentUser.getLastName());
        System.out.println("Email: " + currentUser.getEmail());
        System.out.println("Phone: " + currentUser.getPhoneNumber());
        System.out.println("Address: " + currentUser.getAddress());
        System.out.println("Registration Date: " + currentUser.getCreatedAt());
    }
    
    private void updateProfile() {
        if (currentUser == null) {
            System.out.println(" Please login first!");
            return;
        }
        
        System.out.println("\n Update Profile");
        System.out.println("-".repeat(15));
        
        try {
            System.out.print("First Name (" + currentUser.getFirstName() + "): ");
            String firstName = SCANNER.nextLine().trim();
            if (!firstName.isEmpty()) currentUser.setFirstName(firstName);
            
            System.out.print("Last Name (" + currentUser.getLastName() + "): ");
            String lastName = SCANNER.nextLine().trim();
            if (!lastName.isEmpty()) currentUser.setLastName(lastName);
            
            System.out.print("Phone (" + currentUser.getPhoneNumber() + "): ");
            String phone = SCANNER.nextLine().trim();
            if (!phone.isEmpty()) currentUser.setPhoneNumber(phone);
            
            System.out.print("Address (" + currentUser.getAddress() + "): ");
            String address = SCANNER.nextLine().trim();
            if (!address.isEmpty()) currentUser.setAddress(address);
            
            boolean updated = userService.updateUserProfile(currentUser);
            if (updated) {
                System.out.println(" Profile updated successfully!");
            } else {
                System.out.println(" Profile update failed!");
            }
            
        } catch (Exception e) {
            System.out.println(" Error updating profile: " + e.getMessage());
        }
    }
    
    private void logout() {
        currentUser = null;
        System.out.println(" Logged out successfully!");
    }
    
    private void viewAllCustomers() {
        if (!requireAdmin()) return;
        
        System.out.println("\n All Customers");
        System.out.println("-".repeat(15));
        
        try {
            List<User> users = userService.getAllUsers();
            if (users.isEmpty()) {
                System.out.println("No customers found.");
            } else {
                System.out.printf("%-5s %-15s %-15s %-25s %-15s%n", 
                    "ID", "First Name", "Last Name", "Email", "Phone");
                System.out.println("-".repeat(80));
                
                for (User user : users) {
                    System.out.printf("%-5d %-15s %-15s %-25s %-15s%n",
                        user.getUserId(),
                        user.getFirstName(),
                        user.getLastName(),
                        user.getEmail(),
                        user.getPhoneNumber());
                }
            }
        } catch (Exception e) {
            System.out.println(" Error retrieving customers: " + e.getMessage());
        }
    }
    
    private void checkEmailAvailability() {
        System.out.print("\nEnter email to check: ");
        String email = SCANNER.nextLine().trim();
        
        try {
            boolean isAvailable = userService.isEmailAvailable(email);
            if (isAvailable) {
                System.out.println(" Email is available!");
            } else {
                System.out.println(" Email is already taken!");
            }
        } catch (Exception e) {
            System.out.println(" Error checking email: " + e.getMessage());
        }
    }
    
    // ==================== PRODUCT METHODS ====================
    
    private void addProduct() {
        if (!requireAdmin()) return;
        
        System.out.println("\n Add New Product");
        System.out.println("-".repeat(18));
        
        try {
            System.out.print("Product Name: ");
            String name = SCANNER.nextLine().trim();
            
            System.out.print("Description: ");
            String description = SCANNER.nextLine().trim();
            
            System.out.print("Price: $");
            BigDecimal price = new BigDecimal(SCANNER.nextLine().trim());
            
            System.out.print("Category ID: ");
            long categoryId = Long.parseLong(SCANNER.nextLine().trim());
            
            System.out.print("Stock Quantity: ");
            int stockQuantity = Integer.parseInt(SCANNER.nextLine().trim());
            
            Product product = new Product(name, description, price, stockQuantity, categoryId);
            Product addedProduct = productService.addProduct(product);
            
            if (addedProduct != null) {
                System.out.println(" Product added successfully! Product ID: " + addedProduct.getProductId());
            } else {
                System.out.println(" Failed to add product!");
            }
            
        } catch (NumberFormatException e) {
            System.out.println(" Invalid number format!");
        } catch (Exception e) {
            System.out.println(" Error adding product: " + e.getMessage());
        }
    }
    
    private void viewAllProducts() {
        System.out.println("\n All Products");
        System.out.println("-".repeat(15));
        
        try {
            List<Product> products = productService.getAllProducts();
            if (products.isEmpty()) {
                System.out.println("No products found.");
            } else {
                System.out.printf("%-5s %-20s %-30s %-10s %-10s %-8s%n", 
                    "ID", "Name", "Description", "Price", "Category", "Stock");
                System.out.println("-".repeat(90));
                
                for (Product product : products) {
                    System.out.printf("%-5d %-20s %-30s $%-9.2f %-10d %-8d%n",
                        product.getProductId(),
                        product.getName().length() > 20 ? product.getName().substring(0, 17) + "..." : product.getName(),
                        product.getDescription().length() > 30 ? product.getDescription().substring(0, 27) + "..." : product.getDescription(),
                        product.getPrice(),
                        product.getCategoryId(),
                        product.getStockQuantity());
                }
            }
        } catch (Exception e) {
            System.out.println(" Error retrieving products: " + e.getMessage());
        }
    }
    
    private void searchProducts() {
        System.out.print("\nEnter product name to search: ");
        String searchTerm = SCANNER.nextLine().trim();
        
        try {
            List<Product> products = productService.searchProducts(searchTerm);
            if (products.isEmpty()) {
                System.out.println("No products found matching: " + searchTerm);
            } else {
                System.out.println("\n Search Results:");
                System.out.printf("%-5s %-20s %-30s %-10s %-10s %-8s%n", 
                    "ID", "Name", "Description", "Price", "Category", "Stock");
                System.out.println("-".repeat(90));
                
                for (Product product : products) {
                    System.out.printf("%-5d %-20s %-30s $%-9.2f %-10d %-8d%n",
                        product.getProductId(),
                        product.getName().length() > 20 ? product.getName().substring(0, 17) + "..." : product.getName(),
                        product.getDescription().length() > 30 ? product.getDescription().substring(0, 27) + "..." : product.getDescription(),
                        product.getPrice(),
                        product.getCategoryId(),
                        product.getStockQuantity());
                }
            }
        } catch (Exception e) {
            System.out.println(" Error searching products: " + e.getMessage());
        }
    }
    
    private void updateProduct() {
        if (!requireAdmin()) return;
        
        System.out.print("\nEnter Product ID to update: ");
        try {
            String productIdStr = SCANNER.nextLine().trim();
            Long productId = Long.valueOf(productIdStr);
            Product product = productService.getProductById(productId);
            
            if (product == null) {
                System.out.println(" Product not found!");
                return;
            }
            
            System.out.println("\n Update Product (press Enter to keep current value)");
            System.out.println("-".repeat(45));
            
            System.out.print("Name (" + product.getName() + "): ");
            String name = SCANNER.nextLine().trim();
            if (!name.isEmpty()) product.setName(name);
            
            System.out.print("Description (" + product.getDescription() + "): ");
            String description = SCANNER.nextLine().trim();
            if (!description.isEmpty()) product.setDescription(description);
            
            System.out.print("Price ($" + product.getPrice() + "): ");
            String priceStr = SCANNER.nextLine().trim();
            if (!priceStr.isEmpty()) product.setPrice(new BigDecimal(priceStr));
            
            System.out.print("Stock Quantity (" + product.getStockQuantity() + "): ");
            String stockStr = SCANNER.nextLine().trim();
            if (!stockStr.isEmpty()) {
                Integer stockQuantity = Integer.valueOf(stockStr);
                product.setStockQuantity(stockQuantity);
            }
            
            boolean updated = productService.updateProduct(product);
            if (updated) {
                System.out.println(" Product updated successfully!");
            } else {
                System.out.println(" Failed to update product!");
            }
            
        } catch (NumberFormatException e) {
            System.out.println(" Invalid number format!");
        } catch (Exception e) {
            System.out.println(" Error updating product: " + e.getMessage());
        }
    }
    
    private void deleteProduct() {
        if (!requireAdmin()) return;
        
        System.out.print("\nEnter Product ID to delete: ");
        try {
            String productIdStr = SCANNER.nextLine().trim();
            
            System.out.print("Are you sure you want to delete this product? (yes/no): ");
            String confirm = SCANNER.nextLine().trim().toLowerCase();
            
            if (confirm.equals("yes") || confirm.equals("y")) {
                Long productId = Long.valueOf(productIdStr);
                boolean deleted = productService.deleteProduct(productId);
                if (deleted) {
                    System.out.println(" Product deleted successfully!");
                } else {
                    System.out.println(" Failed to delete product!");
                }
            } else {
                System.out.println(" Delete operation cancelled.");
            }
            
        } catch (NumberFormatException e) {
            System.out.println(" Invalid Product ID!");
        } catch (Exception e) {
            System.out.println(" Error deleting product: " + e.getMessage());
        }
    }
    
    private void viewProductById() {
        System.out.print("\nEnter Product ID: ");
        try {
            String productIdStr = SCANNER.nextLine().trim();
            Long productId = Long.valueOf(productIdStr);
            Product product = productService.getProductById(productId);
            
            if (product != null) {
                System.out.println("\n Product Details");
                System.out.println("-".repeat(18));
                System.out.println("ID: " + product.getProductId());
                System.out.println("Name: " + product.getName());
                System.out.println("Description: " + product.getDescription());
                System.out.println("Price: $" + product.getPrice());
                System.out.println("Category ID: " + product.getCategoryId());
                System.out.println("Stock: " + product.getStockQuantity());
                System.out.println("Created: " + product.getCreatedAt());
            } else {
                System.out.println(" Product not found!");
            }
            
        } catch (NumberFormatException e) {
            System.out.println(" Invalid Product ID!");
        } catch (Exception e) {
            System.out.println(" Error retrieving product: " + e.getMessage());
        }
    }
    
    private void viewProductsByCategory() {
        System.out.print("\nEnter Category ID: ");
        try {
            String categoryIdStr = SCANNER.nextLine().trim();
            Long categoryId = Long.valueOf(categoryIdStr);
            List<Product> products = productService.getProductsByCategory(categoryId);
            
            if (products.isEmpty()) {
                System.out.println("No products found in this category.");
            } else {
                System.out.println("\n Products in Category " + categoryIdStr);
                System.out.printf("%-5s %-20s %-30s %-10s %-8s%n", 
                    "ID", "Name", "Description", "Price", "Stock");
                System.out.println("-".repeat(80));
                
                for (Product product : products) {
                    System.out.printf("%-5d %-20s %-30s $%-9.2f %-8d%n",
                        product.getProductId(),
                        product.getName().length() > 20 ? product.getName().substring(0, 17) + "..." : product.getName(),
                        product.getDescription().length() > 30 ? product.getDescription().substring(0, 27) + "..." : product.getDescription(),
                        product.getPrice(),
                        product.getStockQuantity());
                }
            }
        } catch (NumberFormatException e) {
            System.out.println(" Invalid Category ID!");
        } catch (Exception e) {
            System.out.println(" Error retrieving products: " + e.getMessage());
        }
    }
    
    // ==================== ORDER METHODS ====================
    
    private void createOrder() {
        if (currentUser == null) {
            System.out.println(" Please login first!");
            return;
        }
        
        System.out.println("\n🛒 Create New Order");
        System.out.println("-".repeat(19));
        
        try {
            List<OrderItem> orderItems = new ArrayList<>();
            BigDecimal totalAmount = BigDecimal.ZERO;
            
            while (true) {
                System.out.print("Enter Product ID (or 'done' to finish): ");
                String input = SCANNER.nextLine().trim();
                
                if (input.equalsIgnoreCase("done")) {
                    break;
                }
                
                try {
                    Long productId = Long.valueOf(input);
                    Product product = productService.getProductById(productId);
                    
                    if (product == null) {
                        System.out.println(" Product not found!");
                        continue;
                    }
                    
                    System.out.println("Product: " + product.getName() + " - $" + product.getPrice());
                    System.out.print("Quantity: ");
                    int quantity = Integer.parseInt(SCANNER.nextLine().trim());
                    
                    if (quantity <= 0) {
                        System.out.println(" Quantity must be positive!");
                        continue;
                    }
                    
                    if (quantity > product.getStockQuantity()) {
                        System.out.println(" Not enough stock! Available: " + product.getStockQuantity());
                        continue;
                    }
                    
                    BigDecimal itemPrice = product.getPrice();
                    BigDecimal itemTotal = itemPrice.multiply(BigDecimal.valueOf(quantity));
                    
                    OrderItem orderItem = new OrderItem(null, product.getProductId(), quantity, itemPrice);
                    orderItems.add(orderItem);
                    totalAmount = totalAmount.add(itemTotal);
                    
                    System.out.println(" Added to cart: " + quantity + " x " + product.getName() + " = $" + itemTotal);
                    
                } catch (NumberFormatException e) {
                    System.out.println(" Invalid input!");
                }
            }
            
            if (orderItems.isEmpty()) {
                System.out.println(" No items added to order!");
                return;
            }
            
            System.out.println("\n Order Summary:");
            System.out.println("Total Amount: $" + totalAmount);
            System.out.print("Confirm order? (yes/no): ");
            String confirm = SCANNER.nextLine().trim().toLowerCase();
            
            if (confirm.equals("yes") || confirm.equals("y")) {
                // Create Order object with default shipping address
                Order newOrder = new Order(currentUser.getUserId(), totalAmount, 
                    currentUser.getAddress() != null ? currentUser.getAddress() : "Default Address");
                
                Order order = orderService.createOrder(newOrder, orderItems);
                if (order != null) {
                    System.out.println(" Order created successfully! Order ID: " + order.getOrderId());
                } else {
                    System.out.println(" Failed to create order!");
                }
            } else {
                System.out.println(" Order cancelled.");
            }
            
        } catch (Exception e) {
            System.out.println(" Error creating order: " + e.getMessage());
        }
    }
    
    private void viewMyOrders() {
        if (currentUser == null) {
            System.out.println(" Please login first!");
            return;
        }
        
        try {
            List<Order> orders = orderService.getOrdersByUserId(currentUser.getUserId());
            if (orders.isEmpty()) {
                System.out.println("No orders found.");
            } else {
                System.out.println("\n🛒 My Orders");
                System.out.printf("%-8s %-12s %-10s %-15s %-20s%n", 
                    "Order ID", "Total", "Status", "Payment", "Order Date");
                System.out.println("-".repeat(70));
                
                for (Order order : orders) {
                    System.out.printf("%-8d $%-11.2f %-10s %-15s %-20s%n",
                        order.getOrderId(),
                        order.getTotalAmount(),
                        order.getStatus(),
                        order.getPaymentStatus(),
                        order.getCreatedAt().toString().substring(0, 19));
                }
            }
        } catch (Exception e) {
            System.out.println(" Error retrieving orders: " + e.getMessage());
        }
    }
    
    private void viewOrderDetails() {
        if (currentUser == null) {
            System.out.println(" Please login first!");
            return;
        }
        
        System.out.print("\nEnter Order ID: ");
        try {
            String orderIdStr = SCANNER.nextLine().trim();
            Long orderId = Long.valueOf(orderIdStr);
            Order order = orderService.getOrderById(orderId);
            
            if (order == null || !order.getUserId().equals(currentUser.getUserId())) {
                System.out.println(" Order not found or access denied!");
                return;
            }
            
            System.out.println("\n Order Details");
            System.out.println("-".repeat(16));
            System.out.println("Order ID: " + order.getOrderId());
            System.out.println("Total Amount: $" + order.getTotalAmount());
            System.out.println("Status: " + order.getStatus());
            System.out.println("Payment Status: " + order.getPaymentStatus());
            System.out.println("Order Date: " + order.getCreatedAt());
            
            List<OrderItem> items = orderService.getOrderItems(order.getOrderId());
            if (!items.isEmpty()) {
                System.out.println("\nOrder Items:");
                System.out.printf("%-12s %-8s %-10s %-10s%n", "Product ID", "Quantity", "Price", "Total");
                System.out.println("-".repeat(45));
                
                for (OrderItem item : items) {
                    BigDecimal itemTotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    System.out.printf("%-12d %-8d $%-9.2f $%-9.2f%n",
                        item.getProductId(),
                        item.getQuantity(),
                        item.getPrice(),
                        itemTotal);
                }
            }
            
        } catch (NumberFormatException e) {
            System.out.println(" Invalid Order ID!");
        } catch (Exception e) {
            System.out.println(" Error retrieving order details: " + e.getMessage());
        }
    }
    
    private void cancelOrder() {
        if (currentUser == null) {
            System.out.println(" Please login first!");
            return;
        }
        
        System.out.print("\nEnter Order ID to cancel: ");
        try {
            String orderIdStr = SCANNER.nextLine().trim();
            
            System.out.print("Are you sure you want to cancel this order? (yes/no): ");
            String confirm = SCANNER.nextLine().trim().toLowerCase();
            
            if (confirm.equals("yes") || confirm.equals("y")) {
                Long orderId = Long.valueOf(orderIdStr);
                boolean cancelled = orderService.cancelOrder(orderId);
                if (cancelled) {
                    System.out.println(" Order cancelled successfully!");
                } else {
                    System.out.println(" Failed to cancel order!");
                }
            } else {
                System.out.println(" Cancel operation aborted.");
            }
            
        } catch (NumberFormatException e) {
            System.out.println(" Invalid Order ID!");
        } catch (Exception e) {
            System.out.println(" Error cancelling order: " + e.getMessage());
        }
    }
    
    private void updateOrderStatus() {
        // Require admin privileges for updating order status
        if (!requireAdmin()) {
            return;
        }
        
        System.out.print("\nEnter Order ID: ");
        try {
            String orderIdStr = SCANNER.nextLine().trim();
            
            System.out.println("Available statuses: PENDING, PROCESSING, SHIPPED, DELIVERED, CANCELLED");
            System.out.print("Enter new status: ");
            String status = SCANNER.nextLine().trim().toUpperCase();
            
            Long orderId = Long.valueOf(orderIdStr);
            boolean updated = orderService.updateOrderStatus(orderId, status);
            if (updated) {
                System.out.println(" Order status updated successfully!");
            } else {
                System.out.println(" Failed to update order status!");
            }
            
        } catch (NumberFormatException e) {
            System.out.println(" Invalid Order ID!");
        } catch (Exception e) {
            System.out.println(" Error updating order status: " + e.getMessage());
        }
    }
    
    private void viewAllOrders() {
        if (!requireAdmin()) return;
        
        System.out.println("\n All Orders (Admin View)");
        System.out.println("-".repeat(25));
        
        try {
            List<Order> orders = orderService.getAllOrders();
            if (orders.isEmpty()) {
                System.out.println("No orders found.");
            } else {
                System.out.printf("%-8s %-8s %-12s %-10s %-15s %-20s%n", 
                    "Order ID", "User ID", "Total", "Status", "Payment", "Order Date");
                System.out.println("-".repeat(80));
                
                for (Order order : orders) {
                    System.out.printf("%-8d %-8d $%-11.2f %-10s %-15s %-20s%n",
                        order.getOrderId(),
                        order.getUserId(),
                        order.getTotalAmount(),
                        order.getStatus(),
                        order.getPaymentStatus(),
                        order.getCreatedAt().toString().substring(0, 19));
                }
            }
        } catch (Exception e) {
            System.out.println(" Error retrieving orders: " + e.getMessage());
        }
    }
    
    // ==================== UTILITY METHODS ====================
    
    private int getAllUsersCount() {
        try {
            return userService.getAllUsers().size();
        } catch (Exception e) {
            return 0;
        }
    }
    
    private int getAllProductsCount() {
        try {
            return productService.getAllProducts().size();
        } catch (Exception e) {
            return 0;
        }
    }
    
    private int getAllOrdersCount() {
        try {
            return orderService.getAllOrders().size();
        } catch (Exception e) {
            return 0;
        }
    }
    
    // Authentication and Authorization Helper Methods
    
    /**
     * Check if user is logged in
     */
    private boolean isLoggedIn() {
        return currentUser != null;
    }
    
    /**
     * Check if current user is an admin
     */
    private boolean isAdmin() {
        return isLoggedIn() && currentUser.getRole() == User.Role.ADMIN;
    }
    
    /**
     * Check if user is logged in and show error if not
     */
    private boolean requireLogin() {
        if (!isLoggedIn()) {
            System.out.println(" You must be logged in to access this feature!");
            System.out.println("Please login first (option 1).");
            return false;
        }
        return true;
    }
    
    /**
     * Check if user is admin and show error if not
     */
    private boolean requireAdmin() {
        if (!requireLogin()) {
            return false;
        }
        if (!isAdmin()) {
            System.out.println(" Access denied! This feature requires administrator privileges.");
            System.out.println("Current user role: " + currentUser.getRole());
            return false;
        }
        return true;
    }
}
