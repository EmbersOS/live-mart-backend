package com.spring.livemart.controller;

import com.spring.livemart.model.User;
import com.spring.livemart.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/retailers")
public class RetailerController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private com.spring.livemart.repo.ProductRepository productRepository;

    @Autowired
    private com.spring.livemart.repo.RetailerRepository retailerRepository;

    @Autowired
    private com.spring.livemart.repo.WholesaleCartItemRepository wholesaleCartItemRepository;

    @Autowired
    private com.spring.livemart.repo.WholesaleProductRepository wholesaleProductRepository;

    @Autowired
    private com.spring.livemart.repo.WholesaleOrderRepository wholesaleOrderRepository;

    @Autowired
    private com.spring.livemart.repo.WholesalerRepository wholesalerRepository;

    @Autowired
    private com.spring.livemart.repo.OrderItemRepository orderItemRepository;
    
    @Autowired
    private com.spring.livemart.repo.OrderRepository orderRepository;


    @GetMapping("/me")
    public ResponseEntity<?> getCurrentRetailer() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }

        String email = null;
        if (auth.getPrincipal() instanceof OAuth2User) {
            email = ((OAuth2User) auth.getPrincipal()).getAttribute("email");
        }

        if (email == null) {
            return ResponseEntity.status(401).build();
        }

        Optional<User> userOptional = userRepository.findByEmail(email);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            if ("retailer".equals(user.getRole())) {
                java.util.Optional<com.spring.livemart.model.Retailer> retailerOpt = retailerRepository.findByUserId(user.getId());
                if (retailerOpt.isPresent()) {
                    return ResponseEntity.ok(java.util.Map.of("retailer", retailerOpt.get()));
                }
            }
        }

        return ResponseEntity.notFound().build();
    }

    @org.springframework.web.bind.annotation.PostMapping("/me")
    public ResponseEntity<?> updateRetailerProfile(@org.springframework.web.bind.annotation.RequestBody java.util.Map<String, String> payload) {
        User user = getAuthenticatedRetailer();
        if (user == null) return ResponseEntity.status(401).build();

        java.util.Optional<com.spring.livemart.model.Retailer> retailerOpt = retailerRepository.findByUserId(user.getId());
        if (retailerOpt.isEmpty()) return ResponseEntity.status(404).body("Retailer profile not found");

        com.spring.livemart.model.Retailer retailer = retailerOpt.get();
        if (payload.containsKey("address")) retailer.setAddress(payload.get("address"));
        if (payload.containsKey("phone")) retailer.setPhoneNumber(payload.get("phone"));
        
        retailerRepository.save(retailer);
        return ResponseEntity.ok(retailer);
    }

    @GetMapping("/products")
    public ResponseEntity<?> getRetailerProducts() {
        User user = getAuthenticatedRetailer();
        if (user == null) return ResponseEntity.status(401).build();

        java.util.Optional<com.spring.livemart.model.Retailer> retailerOpt = retailerRepository.findByUserId(user.getId());
        if (retailerOpt.isEmpty()) {
             return ResponseEntity.ok(java.util.Map.of("products", java.util.Collections.emptyList()));
        }

        java.util.List<com.spring.livemart.model.Product> products = productRepository.findByRetailerId(retailerOpt.get().getId());
        return ResponseEntity.ok(java.util.Map.of("products", products));
    }

    @org.springframework.web.bind.annotation.PostMapping("/products")
    public ResponseEntity<?> addProduct(@org.springframework.web.bind.annotation.RequestBody com.spring.livemart.model.Product product) {
        System.out.println("DEBUG: Received product add request: " + product);
        try {
            User user = getAuthenticatedRetailer();
            if (user == null) {
                System.out.println("DEBUG: Retailer not authenticated");
                return ResponseEntity.status(401).build();
            }

            // Find or create Retailer entity
            com.spring.livemart.model.Retailer retailer = retailerRepository.findByUserId(user.getId())
                    .or(() -> retailerRepository.findByEmail(user.getEmail())) // Fallback: try finding by email
                    .map(existingRetailer -> {
                        // If found by email but not linked to this user (or just to be safe), update the user link
                        if (existingRetailer.getUser() == null || !existingRetailer.getUser().getId().equals(user.getId())) {
                            System.out.println("DEBUG: Linking existing retailer " + existingRetailer.getId() + " to user " + user.getId());
                            existingRetailer.setUser(user);
                            return retailerRepository.save(existingRetailer);
                        }
                        return existingRetailer;
                    })
                    .orElseGet(() -> {
                        System.out.println("DEBUG: Creating new Retailer entry for user " + user.getId());
                        com.spring.livemart.model.Retailer newRetailer = new com.spring.livemart.model.Retailer();
                        newRetailer.setUser(user);
                        // Set default values to avoid NOT NULL constraints
                        newRetailer.setName(user.getName()); // Set name from User
                        newRetailer.setEmail(user.getEmail()); // Set email from User
                        newRetailer.setShopName(user.getName() + "'s Shop"); 
                        newRetailer.setGstNumber("PENDING");
                        newRetailer.setAddress("PENDING");
                        newRetailer.setPhoneNumber("PENDING");
                        return retailerRepository.save(newRetailer);
                    });

            product.setRetailerId(retailer.getId());
            System.out.println("DEBUG: Saving product for retailer ID: " + retailer.getId());
            
            com.spring.livemart.model.Product savedProduct = productRepository.save(product);
            System.out.println("DEBUG: Product saved successfully: " + savedProduct.getId());
            
            return ResponseEntity.ok(savedProduct);
        } catch (Exception e) {
            System.out.println("DEBUG: Error adding product: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(java.util.Map.of("error", e.getMessage()));
        }
    }

    @org.springframework.web.bind.annotation.DeleteMapping("/products/{id}")
    public ResponseEntity<?> deleteProduct(@org.springframework.web.bind.annotation.PathVariable int id) {
        User user = getAuthenticatedRetailer();
        if (user == null) return ResponseEntity.status(401).build();

        java.util.Optional<com.spring.livemart.model.Retailer> retailerOpt = retailerRepository.findByUserId(user.getId());
        if (retailerOpt.isEmpty()) return ResponseEntity.notFound().build();

        java.util.Optional<com.spring.livemart.model.Product> productOpt = productRepository.findById(id);
        if (productOpt.isPresent()) {
            com.spring.livemart.model.Product product = productOpt.get();
            if (product.getRetailerId().equals(retailerOpt.get().getId())) {
                productRepository.delete(product);
                return ResponseEntity.ok().build();
            }
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/orders")
    public ResponseEntity<?> getRetailerOrders() {
        User user = getAuthenticatedRetailer();
        if (user == null) return ResponseEntity.status(401).build();
        
        java.util.Optional<com.spring.livemart.model.Retailer> retailerOpt = retailerRepository.findByUserId(user.getId());
        if (retailerOpt.isEmpty()) return ResponseEntity.status(404).body("Retailer profile not found");

        java.util.List<com.spring.livemart.model.OrderItem> orderItems = orderItemRepository.findByProductRetailerId(retailerOpt.get().getId());
        
        java.util.List<java.util.Map<String, Object>> flattenedOrders = new java.util.ArrayList<>();
        
        for (com.spring.livemart.model.OrderItem item : orderItems) {
            java.util.Map<String, Object> flatOrder = new java.util.HashMap<>();
            flatOrder.put("id", item.getOrder().getId() + "-" + item.getId()); // Unique ID for frontend key
            flatOrder.put("order_id", item.getOrder().getId());
            flatOrder.put("product_name", item.getProduct().getName());
            flatOrder.put("product_image", item.getProduct().getImageUrl());
            flatOrder.put("quantity", item.getQuantity());
            flatOrder.put("total_price", item.getPrice().multiply(java.math.BigDecimal.valueOf(item.getQuantity()))); // Item total
            flatOrder.put("status", item.getOrder().getStatus());
            flatOrder.put("created_at", item.getOrder().getCreatedAt());
            flatOrder.put("user_id", item.getOrder().getUser().getId());
            
            flattenedOrders.add(flatOrder);
        }
        
        return ResponseEntity.ok(java.util.Map.of("orders", flattenedOrders));
    }

    @org.springframework.web.bind.annotation.PutMapping("/orders/{orderId}/status")
    public ResponseEntity<?> updateOrderStatus(@org.springframework.web.bind.annotation.PathVariable String orderId, @org.springframework.web.bind.annotation.RequestBody java.util.Map<String, String> payload) {
        System.out.println("DEBUG: Received order status update request for ID: " + orderId + " with payload: " + payload);
        
        User user = getAuthenticatedRetailer();
        if (user == null) {
            System.out.println("DEBUG: User not authenticated or not a retailer");
            return ResponseEntity.status(401).build();
        }

        String[] parts = orderId.split("-");
        Long actualOrderId;
        try {
            actualOrderId = Long.parseLong(parts[0]);
            System.out.println("DEBUG: Parsed actual order ID: " + actualOrderId);
        } catch (NumberFormatException e) {
            System.out.println("DEBUG: Invalid order ID format: " + orderId);
            return ResponseEntity.badRequest().body("Invalid order ID format");
        }

        java.util.Optional<com.spring.livemart.model.Order> orderOpt = orderRepository.findById(actualOrderId);
        if (orderOpt.isEmpty()) {
            System.out.println("DEBUG: Order not found for ID: " + actualOrderId);
            return ResponseEntity.notFound().build();
        }

        com.spring.livemart.model.Order order = orderOpt.get();
        
        java.util.Optional<com.spring.livemart.model.Retailer> retailerOpt = retailerRepository.findByUserId(user.getId());
        if (retailerOpt.isEmpty()) {
            System.out.println("DEBUG: Retailer profile not found for user ID: " + user.getId());
            return ResponseEntity.status(404).body("Retailer profile not found");
        }
        
        Long retailerId = retailerOpt.get().getId();
        System.out.println("DEBUG: Checking authorization for retailer ID: " + retailerId);

        boolean authorized = order.getItems().stream()
                .anyMatch(item -> {
                    boolean match = item.getProduct().getRetailerId().equals(retailerId);
                    if (match) {
                        System.out.println("DEBUG: Found matching item: " + item.getId() + " for product retailer: " + item.getProduct().getRetailerId());
                    }
                    return match;
                });

        if (!authorized) {
             System.out.println("DEBUG: Retailer not authorized to update this order");
             return ResponseEntity.status(403).body("Not authorized to update this order");
        }

        String newStatus = payload.get("status");
        if (newStatus != null) {
            System.out.println("DEBUG: Updating status to: " + newStatus);
            order.setStatus(newStatus);
            orderRepository.save(order);
            System.out.println("DEBUG: Order status updated successfully");
            return ResponseEntity.ok().build();
        }
        System.out.println("DEBUG: Status not provided in payload");
        return ResponseEntity.badRequest().build();
    }

    @GetMapping("/warehouse")
    public ResponseEntity<?> getWarehouseInventory() {
        User retailer = getAuthenticatedRetailer();
        if (retailer == null) return ResponseEntity.status(401).build();
        
        // Mock warehouse inventory for now
        return ResponseEntity.ok(java.util.Map.of("inventory", java.util.Collections.emptyList()));
    }

    @org.springframework.web.bind.annotation.PostMapping("/warehouse/add-to-catalog")
    public ResponseEntity<?> addWarehouseItemToCatalog(@org.springframework.web.bind.annotation.RequestBody com.spring.livemart.model.Product product) {
        // Reuse addProduct logic since the payload is compatible
        return addProduct(product);
    }

    @org.springframework.web.bind.annotation.PostMapping("/cart")
    public ResponseEntity<?> addToCart(@org.springframework.web.bind.annotation.RequestBody java.util.Map<String, Object> payload) {
        try {
            User user = getAuthenticatedRetailer();
            if (user == null) return ResponseEntity.status(401).build();

            java.util.Optional<com.spring.livemart.model.Retailer> retailerOpt = retailerRepository.findByUserId(user.getId());
            if (retailerOpt.isEmpty()) return ResponseEntity.status(404).body("Retailer profile not found");

            com.spring.livemart.model.Retailer retailer = retailerOpt.get();

            int productId = Integer.parseInt(payload.get("product_id").toString());
            int quantity = Integer.parseInt(payload.get("quantity").toString());

            java.util.Optional<com.spring.livemart.model.WholesaleProduct> productOpt = wholesaleProductRepository.findById(productId);
            if (productOpt.isEmpty()) return ResponseEntity.status(404).body("Product not found");

            com.spring.livemart.model.WholesaleProduct product = productOpt.get();

            if (quantity > 0 && product.getStockQuantity() <= 0) {
                return ResponseEntity.badRequest().body("Product is out of stock");
            }
            
            if (quantity > product.getStockQuantity()) {
                 return ResponseEntity.badRequest().body("Requested quantity exceeds available stock");
            }

            java.util.Optional<com.spring.livemart.model.WholesaleCartItem> existingItem = wholesaleCartItemRepository.findByRetailerAndWholesaleProduct(retailer, product);
            int currentCartQuantity = existingItem.map(com.spring.livemart.model.WholesaleCartItem::getQuantity).orElse(0);

            if (quantity > 0 && currentCartQuantity + quantity > product.getStockQuantity()) {
                 return ResponseEntity.badRequest().body("Requested quantity exceeds available stock");
            }

            if (existingItem.isPresent()) {
                com.spring.livemart.model.WholesaleCartItem item = existingItem.get();
                item.setQuantity(item.getQuantity() + quantity);
                if (item.getQuantity() <= 0) {
                    wholesaleCartItemRepository.delete(item);
                } else {
                    wholesaleCartItemRepository.save(item);
                }
                return ResponseEntity.ok(java.util.Map.of("quantity", item.getQuantity()));
            } else if (quantity > 0) {
                com.spring.livemart.model.WholesaleCartItem newItem = new com.spring.livemart.model.WholesaleCartItem();
                newItem.setRetailer(retailer);
                newItem.setWholesaleProduct(product);
                newItem.setQuantity(quantity);
                wholesaleCartItemRepository.save(newItem);
                return ResponseEntity.ok(java.util.Map.of("quantity", quantity));
            }

            return ResponseEntity.ok(java.util.Map.of("quantity", 0));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error adding to cart: " + e.getMessage());
        }
    }

    @GetMapping("/cart")
    public ResponseEntity<?> getCart() {
        User user = getAuthenticatedRetailer();
        if (user == null) return ResponseEntity.status(401).build();

        java.util.Optional<com.spring.livemart.model.Retailer> retailerOpt = retailerRepository.findByUserId(user.getId());
        if (retailerOpt.isEmpty()) return ResponseEntity.status(404).body("Retailer profile not found");

        java.util.List<com.spring.livemart.model.WholesaleCartItem> cartItems = wholesaleCartItemRepository.findByRetailerId(retailerOpt.get().getId());
        return ResponseEntity.ok(java.util.Map.of("cart", cartItems));
    }

    @org.springframework.web.bind.annotation.DeleteMapping("/cart/{productId}")
    public ResponseEntity<?> removeFromCart(@org.springframework.web.bind.annotation.PathVariable int productId) {
        try {
            User user = getAuthenticatedRetailer();
            if (user == null) return ResponseEntity.status(401).build();

            java.util.Optional<com.spring.livemart.model.Retailer> retailerOpt = retailerRepository.findByUserId(user.getId());
            if (retailerOpt.isEmpty()) return ResponseEntity.status(404).body("Retailer profile not found");

            com.spring.livemart.model.Retailer retailer = retailerOpt.get();

            java.util.Optional<com.spring.livemart.model.WholesaleProduct> productOpt = wholesaleProductRepository.findById(productId);
            if (productOpt.isEmpty()) return ResponseEntity.status(404).body("Product not found");

            com.spring.livemart.model.WholesaleProduct product = productOpt.get();

            wholesaleCartItemRepository.deleteByRetailerAndWholesaleProduct(retailer, product);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error removing from cart: " + e.getMessage());
        }
    }
    @org.springframework.web.bind.annotation.PostMapping("/purchases/checkout")
    public ResponseEntity<?> checkout(@org.springframework.web.bind.annotation.RequestBody java.util.Map<String, String> payload) {
        try {
            User user = getAuthenticatedRetailer();
            if (user == null) return ResponseEntity.status(401).build();

            java.util.Optional<com.spring.livemart.model.Retailer> retailerOpt = retailerRepository.findByUserId(user.getId());
            if (retailerOpt.isEmpty()) return ResponseEntity.status(404).body("Retailer profile not found");

            com.spring.livemart.model.Retailer retailer = retailerOpt.get();
            String deliveryAddress = payload.get("delivery_address");

            java.util.List<com.spring.livemart.model.WholesaleCartItem> cartItems = wholesaleCartItemRepository.findByRetailerId(retailer.getId());
            if (cartItems.isEmpty()) return ResponseEntity.badRequest().body("Cart is empty");

            // Group items by wholesaler
            java.util.Map<Long, java.util.List<com.spring.livemart.model.WholesaleCartItem>> itemsByWholesaler = cartItems.stream()
                    .collect(java.util.stream.Collectors.groupingBy(item -> item.getWholesaleProduct().getWholesalerId()));

            for (java.util.Map.Entry<Long, java.util.List<com.spring.livemart.model.WholesaleCartItem>> entry : itemsByWholesaler.entrySet()) {
                Long wholesalerId = entry.getKey();
                java.util.List<com.spring.livemart.model.WholesaleCartItem> items = entry.getValue();

                java.util.Optional<com.spring.livemart.model.Wholesaler> wholesalerOpt = wholesalerRepository.findById(wholesalerId);
                if (wholesalerOpt.isEmpty()) continue; // Should not happen

                com.spring.livemart.model.WholesaleOrder order = new com.spring.livemart.model.WholesaleOrder();
                order.setRetailer(retailer);
                order.setWholesaler(wholesalerOpt.get());
                order.setStatus("PENDING");
                order.setCreatedAt(java.time.LocalDateTime.now());
                order.setDeliveryAddress(deliveryAddress);
                
                java.math.BigDecimal totalAmount = java.math.BigDecimal.ZERO;
                java.util.List<com.spring.livemart.model.WholesaleOrderItem> orderItems = new java.util.ArrayList<>();

                for (com.spring.livemart.model.WholesaleCartItem cartItem : items) {
                    com.spring.livemart.model.WholesaleOrderItem orderItem = new com.spring.livemart.model.WholesaleOrderItem();
                    orderItem.setWholesaleOrder(order);
                    orderItem.setWholesaleProduct(cartItem.getWholesaleProduct());
                    orderItem.setQuantity(cartItem.getQuantity());
                    orderItem.setPrice(cartItem.getWholesaleProduct().getPrice());
                    
                    totalAmount = totalAmount.add(cartItem.getWholesaleProduct().getPrice().multiply(java.math.BigDecimal.valueOf(cartItem.getQuantity())));
                    orderItems.add(orderItem);
                }

                order.setTotalAmount(totalAmount);
                order.setItems(orderItems);
                wholesaleOrderRepository.save(order);
            }

            // Clear cart
            wholesaleCartItemRepository.deleteAll(cartItems);

            return ResponseEntity.ok().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Checkout failed: " + e.getMessage());
        }
    }



    @GetMapping("/purchases")
    public ResponseEntity<?> getPurchases() {
        User user = getAuthenticatedRetailer();
        if (user == null) return ResponseEntity.status(401).build();

        java.util.Optional<com.spring.livemart.model.Retailer> retailerOpt = retailerRepository.findByUserId(user.getId());
        if (retailerOpt.isEmpty()) return ResponseEntity.status(404).body("Retailer profile not found");

        java.util.List<com.spring.livemart.model.WholesaleOrder> orders = wholesaleOrderRepository.findByRetailerId(retailerOpt.get().getId());
        
        java.util.List<java.util.Map<String, Object>> purchases = new java.util.ArrayList<>();
        
        for (com.spring.livemart.model.WholesaleOrder order : orders) {
            for (com.spring.livemart.model.WholesaleOrderItem item : order.getItems()) {
                java.util.Map<String, Object> purchase = new java.util.HashMap<>();
                purchase.put("id", order.getId() + "-" + item.getId()); // Unique ID for frontend key
                purchase.put("order_id", order.getId());
                purchase.put("product_name", item.getWholesaleProduct().getName());
                purchase.put("product_image", item.getWholesaleProduct().getImageUrl());
                purchase.put("quantity", item.getQuantity());
                purchase.put("total_price", item.getPrice().multiply(java.math.BigDecimal.valueOf(item.getQuantity())));
                purchase.put("status", order.getStatus());
                purchase.put("created_at", order.getCreatedAt());
                purchase.put("delivery_date", null); // TBD
                purchases.add(purchase);
            }
        }

        return ResponseEntity.ok(java.util.Map.of("orders", purchases));
    }

    private User getAuthenticatedRetailer() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return null;

        String email = null;
        if (auth.getPrincipal() instanceof OAuth2User) {
            email = ((OAuth2User) auth.getPrincipal()).getAttribute("email");
        }

        if (email == null) return null;

        Optional<User> userOptional = userRepository.findByEmail(email);
        if (userOptional.isPresent() && "retailer".equals(userOptional.get().getRole())) {
            return userOptional.get();
        }
        return null;
    }
}
