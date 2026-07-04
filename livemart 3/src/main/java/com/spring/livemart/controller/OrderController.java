package com.spring.livemart.controller;

import com.spring.livemart.model.*;
import com.spring.livemart.repo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepo productRepo;

    private User getMockUser() {
        return userRepository.findByEmail("test@example.com")
                .orElseGet(() -> {
                    User u = new User();
                    u.setEmail("test@example.com");
                    u.setName("Test User");
                    return userRepository.save(u);
                });
    }

    @PostMapping("/create-from-cart")
    @Transactional
    public ResponseEntity<?> createOrderFromCart(@RequestBody Map<String, Object> payload) {
        try {
            User user = getMockUser();
            Long addressId = Long.valueOf(payload.get("address_id").toString());
            String paymentMethod = payload.get("payment_method").toString();

            Address address = addressRepository.findById(addressId)
                    .orElseThrow(() -> new RuntimeException("Address not found"));

            List<CartItem> cartItems = cartItemRepository.findByUserId(user.getId());
            if (cartItems.isEmpty()) {
                return ResponseEntity.badRequest().body("Cart is empty");
            }

            // Calculate total
            BigDecimal totalAmount = BigDecimal.ZERO;
            for (CartItem item : cartItems) {
                BigDecimal itemTotal = item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                totalAmount = totalAmount.add(itemTotal);
            }

            // Create Order
            Order order = new Order();
            order.setUser(user);
            order.setAddress(address);
            order.setTotalAmount(totalAmount);
            order.setStatus("CONFIRMED");
            order.setPaymentMethod(paymentMethod);
            order.setPaymentStatus(paymentMethod.equals("card") ? "PAID" : "PENDING");
            order.setCreatedAt(LocalDateTime.now());
            order.setDeliveryDate(LocalDateTime.now().plusDays(7)); // Mock delivery date

            // Create OrderItems
            List<OrderItem> orderItems = new ArrayList<>();
            for (CartItem cartItem : cartItems) {
                OrderItem orderItem = new OrderItem();
                orderItem.setOrder(order);
                orderItem.setProduct(cartItem.getProduct());
                orderItem.setQuantity(cartItem.getQuantity());
                orderItem.setPrice(cartItem.getProduct().getPrice());
                orderItems.add(orderItem);
                
                // Reduce stock
                Product product = cartItem.getProduct();
                product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());
                productRepo.save(product);
            }
            order.setItems(orderItems);

            Order savedOrder = orderRepository.save(order);

            // Clear Cart
            cartItemRepository.deleteAll(cartItems);

            Map<String, Object> response = new HashMap<>();
            response.put("orders", List.of(savedOrder)); // Frontend expects "orders" array
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("ERROR: Exception in createOrderFromCart: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Internal Server Error: " + e.getMessage());
        }
    }
    @GetMapping
    @Transactional
    public ResponseEntity<?> getOrders() {
        System.out.println("DEBUG: getOrders called");
        User user = getMockUser();
        System.out.println("DEBUG: User ID: " + user.getId());
        List<Order> orders = orderRepository.findByUserId(user.getId());
        System.out.println("DEBUG: Orders found: " + orders.size());
        
        // Transform to match frontend expectation if needed, or return as is
        // Frontend expects: id, status, created_at, delivery_date, total_price, quantity, product_image, product_name
        // Since Order has List<OrderItem>, we might need to flatten or pick the first item for display if the UI assumes single product per order,
        // OR the UI might need to handle multiple items.
        // Looking at CustomerOrders.jsx: it accesses order.product_image, order.product_name, order.quantity.
        // This suggests the frontend expects a flattened structure or the Order entity in the frontend is different.
        // However, our Order entity has a list of items.
        // To make it work with the current frontend (which seems to assume 1 item or needs a summary),
        // we should probably map the response.
        
        List<Map<String, Object>> responseOrders = new ArrayList<>();
        for (Order order : orders) {
            Map<String, Object> orderMap = new HashMap<>();
            orderMap.put("id", order.getId());
            orderMap.put("status", order.getStatus());
            orderMap.put("created_at", order.getCreatedAt());
            orderMap.put("delivery_date", order.getDeliveryDate());
            orderMap.put("total_price", order.getTotalAmount());
            orderMap.put("payment_method", order.getPaymentMethod());
            orderMap.put("payment_status", order.getPaymentStatus());
            
            // Summary from first item for display
            if (!order.getItems().isEmpty()) {
                OrderItem firstItem = order.getItems().get(0);
                if (firstItem.getProduct() != null) {
                    orderMap.put("product_name", firstItem.getProduct().getName());
                    orderMap.put("product_image", firstItem.getProduct().getImageUrl());
                } else {
                    orderMap.put("product_name", "Unknown Product");
                    orderMap.put("product_image", null);
                }
                orderMap.put("product_price", firstItem.getPrice());
                
                // Total quantity
                int totalQty = order.getItems().stream().mapToInt(OrderItem::getQuantity).sum();
                orderMap.put("quantity", totalQty);
            } else {
                orderMap.put("product_name", "Unknown");
                orderMap.put("quantity", 0);
            }
            
            responseOrders.add(orderMap);
        }

        return ResponseEntity.ok(Map.of("orders", responseOrders));
    }
}
