package com.ecommerce.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.dto.CreateOrderRequest;
import com.ecommerce.model.Order;
import com.ecommerce.model.OrderItem;
import com.ecommerce.service.OrderService;

/**
 * REST Controller for Order management
 */
@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:5173")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * Create new order
     */
    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody CreateOrderRequest request) {
        try {
            System.out.println("=== CREATE ORDER DEBUG ===");
            System.out.println("User ID: " + request.getUserId());
            System.out.println("Total Amount: " + request.getTotalAmount());
            System.out.println("Order Items Count: " + (request.getOrderItems() != null ? request.getOrderItems().size() : 0));
            
            // Create Order object
            Order order = new Order();
            order.setUserId(request.getUserId());
            order.setTotalAmount(request.getTotalAmount());
            order.setStatus(request.getStatus() != null ? request.getStatus() : "PENDING");
            
            // Create OrderItem objects
            List<OrderItem> orderItems = new ArrayList<>();
            if (request.getOrderItems() != null) {
                for (CreateOrderRequest.OrderItemRequest itemRequest : request.getOrderItems()) {
                    OrderItem orderItem = new OrderItem();
                    orderItem.setProductId(itemRequest.getProductId());
                    orderItem.setQuantity(itemRequest.getQuantity());
                    orderItem.setUnitPrice(itemRequest.getPrice());
                    orderItems.add(orderItem);
                    
                    System.out.println("Order Item - Product ID: " + itemRequest.getProductId() + 
                                     ", Quantity: " + itemRequest.getQuantity() + 
                                     ", Price: " + itemRequest.getPrice());
                }
            }
            
            Order savedOrder = orderService.createOrder(order, orderItems);
            System.out.println("Order created successfully with ID: " + savedOrder.getOrderId());
            System.out.println("=== END CREATE ORDER DEBUG ===");
            
            return ResponseEntity.ok(savedOrder);
        } catch (Exception e) {
            System.err.println("Error creating order: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Failed to create order: " + e.getMessage());
        }
    }

    /**
     * Get order by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(@PathVariable Long id) {
        try {
            Order order = orderService.getOrderById(id);
            if (order != null) {
                return ResponseEntity.ok(order);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Get orders by user ID
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> getOrdersByUserId(@PathVariable Long userId) {
        try {
            List<Order> orders = orderService.getOrdersByUserId(userId);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get all orders (Admin only)
     */
    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        try {
            List<Order> orders = orderService.getAllOrders();
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Update order status (Admin only)
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long id, @RequestBody StatusUpdateRequest request) {
        try {
            System.out.println("=== UPDATE ORDER STATUS DEBUG ===");
            System.out.println("Order ID: " + id + ", New Status: " + request.getStatus());
            
            boolean updated = orderService.updateOrderStatus(id, request.getStatus());
            if (updated) {
                System.out.println("Order status updated successfully");
                return ResponseEntity.ok("Order status updated successfully");
            } else {
                System.out.println("Failed to update order status");
                return ResponseEntity.badRequest().body("Failed to update order status");
            }
        } catch (Exception e) {
            System.err.println("Update order status error: " + e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Cancel order (Customer can cancel their own orders, Admin can cancel any)
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable Long id, @RequestBody CancelOrderRequest request) {
        try {
            System.out.println("=== CANCEL ORDER DEBUG ===");
            System.out.println("Order ID: " + id + ", User ID: " + request.getUserId());
            
            // Check if user owns the order or is admin (validation can be added here)
            boolean cancelled = orderService.cancelOrder(id);
            if (cancelled) {
                System.out.println("Order cancelled successfully");
                return ResponseEntity.ok("Order cancelled successfully");
            } else {
                System.out.println("Failed to cancel order - may be already processed or not found");
                return ResponseEntity.badRequest().body("Cannot cancel order - it may be already processed or not found");
            }
        } catch (Exception e) {
            System.err.println("Cancel order error: " + e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Get order details with items
     */
    @GetMapping("/{id}/details")
    public ResponseEntity<?> getOrderDetails(@PathVariable Long id) {
        try {
            System.out.println("=== GET ORDER DETAILS DEBUG ===");
            System.out.println("Order ID: " + id);
            
            Order order = orderService.getOrderById(id);
            if (order != null) {
                List<OrderItem> orderItems = orderService.getOrderItems(id);
                System.out.println("Found order with " + orderItems.size() + " items");
                
                // Create response with order and items
                OrderDetailsResponse response = new OrderDetailsResponse();
                response.setOrder(order);
                response.setOrderItems(orderItems);
                
                return ResponseEntity.ok(response);
            } else {
                System.out.println("Order not found");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            System.err.println("Get order details error: " + e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Inner class for order creation request
     */
    public static class OrderRequest {
        private Order order;
        private List<OrderItem> orderItems;

        public Order getOrder() {
            return order;
        }

        public void setOrder(Order order) {
            this.order = order;
        }

        public List<OrderItem> getOrderItems() {
            return orderItems;
        }

        public void setOrderItems(List<OrderItem> orderItems) {
            this.orderItems = orderItems;
        }
    }

    /**
     * Inner class for status update request
     */
    public static class StatusUpdateRequest {
        private String status;

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }

    /**
     * Inner class for cancel order request
     */
    public static class CancelOrderRequest {
        private Long userId;

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }
    }

    /**
     * Inner class for order details response
     */
    public static class OrderDetailsResponse {
        private Order order;
        private List<OrderItem> orderItems;

        public Order getOrder() {
            return order;
        }

        public void setOrder(Order order) {
            this.order = order;
        }

        public List<OrderItem> getOrderItems() {
            return orderItems;
        }

        public void setOrderItems(List<OrderItem> orderItems) {
            this.orderItems = orderItems;
        }
    }
}