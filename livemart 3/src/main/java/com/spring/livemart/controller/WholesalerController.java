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
@RequestMapping("/api/wholesalers")
public class WholesalerController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private com.spring.livemart.repo.WholesaleProductRepository wholesaleProductRepository;

    @Autowired
    private com.spring.livemart.repo.WholesalerRepository wholesalerRepository;

    @Autowired
    private com.spring.livemart.repo.WholesaleOrderRepository wholesaleOrderRepository;



    @GetMapping("/me")
    public ResponseEntity<?> getCurrentWholesaler() {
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
            if ("wholesaler".equals(user.getRole())) {
                return ResponseEntity.ok(user);
            }
        }

        return ResponseEntity.notFound().build();
    }

    @GetMapping("/products")
    public ResponseEntity<?> getWholesaleProducts() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }

        String email = null;
        if (auth.getPrincipal() instanceof OAuth2User) {
            email = ((OAuth2User) auth.getPrincipal()).getAttribute("email");
        }

        if (email == null) return ResponseEntity.status(401).build();

        Optional<User> userOptional = userRepository.findByEmail(email);
        if (userOptional.isEmpty()) return ResponseEntity.status(401).build();
        
        User user = userOptional.get();

        if ("retailer".equals(user.getRole())) {
            // Retailer sees ALL products (Market View)
            java.util.List<com.spring.livemart.model.WholesaleProduct> allProducts = wholesaleProductRepository.findAll();
            return ResponseEntity.ok(java.util.Map.of("products", allProducts));
        } else if ("wholesaler".equals(user.getRole())) {
            // Wholesaler sees ONLY their products (Inventory View)
            Optional<com.spring.livemart.model.Wholesaler> wholesalerOpt = wholesalerRepository.findByUserId(user.getId());
            if (wholesalerOpt.isEmpty()) {
                 return ResponseEntity.ok(java.util.Map.of("products", java.util.Collections.emptyList()));
            }
            java.util.List<com.spring.livemart.model.WholesaleProduct> products = wholesaleProductRepository.findByWholesalerId(wholesalerOpt.get().getId());
            return ResponseEntity.ok(java.util.Map.of("products", products));
        }

        return ResponseEntity.status(403).build();
    }

    @org.springframework.web.bind.annotation.PostMapping("/products")
    public ResponseEntity<?> addProduct(@org.springframework.web.bind.annotation.RequestBody com.spring.livemart.model.WholesaleProduct product) {
        try {
            User user = getAuthenticatedWholesaler();
            if (user == null) return ResponseEntity.status(401).build();

            // Find or create Wholesaler entity
            com.spring.livemart.model.Wholesaler wholesaler = wholesalerRepository.findByUserId(user.getId())
                    .or(() -> wholesalerRepository.findByEmail(user.getEmail()))
                    .map(existingWholesaler -> {
                        if (existingWholesaler.getUser() == null || !existingWholesaler.getUser().getId().equals(user.getId())) {
                            existingWholesaler.setUser(user);
                            return wholesalerRepository.save(existingWholesaler);
                        }
                        return existingWholesaler;
                    })
                    .orElseGet(() -> {
                        com.spring.livemart.model.Wholesaler newWholesaler = new com.spring.livemart.model.Wholesaler();
                        newWholesaler.setUser(user);
                        newWholesaler.setName(user.getName());
                        newWholesaler.setEmail(user.getEmail());
                        newWholesaler.setShopName(user.getName() + "'s Wholesale");
                        newWholesaler.setGstNumber("PENDING");
                        newWholesaler.setAddress("PENDING");
                        newWholesaler.setPhoneNumber("PENDING");
                        return wholesalerRepository.save(newWholesaler);
                    });

            product.setWholesalerId(wholesaler.getId());
            com.spring.livemart.model.WholesaleProduct savedProduct = wholesaleProductRepository.save(product);
            return ResponseEntity.ok(savedProduct);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(java.util.Map.of("error", e.getMessage()));
        }
    }

    @org.springframework.web.bind.annotation.DeleteMapping("/products/{id}")
    public ResponseEntity<?> deleteProduct(@org.springframework.web.bind.annotation.PathVariable int id) {
        User user = getAuthenticatedWholesaler();
        if (user == null) return ResponseEntity.status(401).build();

        Optional<com.spring.livemart.model.Wholesaler> wholesalerOpt = wholesalerRepository.findByUserId(user.getId());
        if (wholesalerOpt.isEmpty()) return ResponseEntity.notFound().build();

        Optional<com.spring.livemart.model.WholesaleProduct> productOpt = wholesaleProductRepository.findById(id);
        if (productOpt.isPresent()) {
            com.spring.livemart.model.WholesaleProduct product = productOpt.get();
            if (product.getWholesalerId().equals(wholesalerOpt.get().getId())) {
                wholesaleProductRepository.delete(product);
                return ResponseEntity.ok().build();
            }
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/orders")
    public ResponseEntity<?> getWholesalerOrders() {
        User user = getAuthenticatedWholesaler();
        if (user == null) return ResponseEntity.status(401).build();

        Optional<com.spring.livemart.model.Wholesaler> wholesalerOpt = wholesalerRepository.findByUserId(user.getId());
        if (wholesalerOpt.isEmpty()) return ResponseEntity.status(404).body("Wholesaler profile not found");

        java.util.List<com.spring.livemart.model.WholesaleOrder> orders = wholesaleOrderRepository.findByWholesalerId(wholesalerOpt.get().getId());
        
        java.util.List<java.util.Map<String, Object>> flattenedOrders = new java.util.ArrayList<>();
        
        for (com.spring.livemart.model.WholesaleOrder order : orders) {
            for (com.spring.livemart.model.WholesaleOrderItem item : order.getItems()) {
                java.util.Map<String, Object> flatOrder = new java.util.HashMap<>();
                flatOrder.put("id", order.getId()); // Use Order ID, but this might be duplicated for multiple items. 
                // Wait, frontend uses order.id as key. If we have multiple items per order, we should probably return one entry per item or group them.
                // RetailerOrders.jsx seems to treat each entry as a row. 
                // Let's return one row per item for now, but use a unique ID for the key if possible, or composite.
                // Actually, RetailerOrders.jsx uses `key={order.id}`. If we return multiple rows with same order.id, React will complain.
                // But `RetailerOrders.jsx` also shows "Product" column. This implies it expects line items.
                // Let's use a composite ID for the frontend key if we can, but the frontend uses `order.id` for status updates too.
                // If we split by item, status update on one item might be weird if it's an order-level status.
                // WholesaleOrder has status at Order level.
                // So we should probably group by Order, but the UI shows "Product".
                // If an order has multiple products, how does the UI handle it?
                // The UI maps `filteredOrders.map`.
                // If we have 1 order with 2 items, and we return 2 rows with same `id`, status update on one will update the order status (which affects both rows).
                // This seems acceptable for now given the UI constraints.
                
                flatOrder.put("id", order.getId()); 
                flatOrder.put("product_name", item.getWholesaleProduct().getName());
                flatOrder.put("product_image", item.getWholesaleProduct().getImageUrl());
                flatOrder.put("quantity", item.getQuantity());
                flatOrder.put("total_price", order.getTotalAmount()); // Show total order amount? Or item total? UI says "Total". Usually Order Total.
                flatOrder.put("status", order.getStatus());
                flatOrder.put("created_at", order.getCreatedAt());
                flatOrder.put("retailer_id", order.getRetailer().getId());
                
                flattenedOrders.add(flatOrder);
            }
        }
        
        return ResponseEntity.ok(java.util.Map.of("orders", flattenedOrders));
    }

    @org.springframework.web.bind.annotation.PutMapping("/orders/{orderId}/status")
    public ResponseEntity<?> updateOrderStatus(@org.springframework.web.bind.annotation.PathVariable Long orderId, @org.springframework.web.bind.annotation.RequestBody java.util.Map<String, String> payload) {
        User user = getAuthenticatedWholesaler();
        if (user == null) return ResponseEntity.status(401).build();

        Optional<com.spring.livemart.model.Wholesaler> wholesalerOpt = wholesalerRepository.findByUserId(user.getId());
        if (wholesalerOpt.isEmpty()) return ResponseEntity.status(404).body("Wholesaler profile not found");

        Optional<com.spring.livemart.model.WholesaleOrder> orderOpt = wholesaleOrderRepository.findById(orderId);
        if (orderOpt.isEmpty()) return ResponseEntity.notFound().build();

        com.spring.livemart.model.WholesaleOrder order = orderOpt.get();
        if (!order.getWholesaler().getId().equals(wholesalerOpt.get().getId())) {
             return ResponseEntity.status(403).body("Not authorized to update this order");
        }

        String newStatus = payload.get("status");
        if (newStatus != null) {
            order.setStatus(newStatus);
            wholesaleOrderRepository.save(order);
            


            return ResponseEntity.ok().build();
        }
        return ResponseEntity.badRequest().build();
    }

    private User getAuthenticatedWholesaler() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return null;

        String email = null;
        if (auth.getPrincipal() instanceof OAuth2User) {
            email = ((OAuth2User) auth.getPrincipal()).getAttribute("email");
        }

        if (email == null) return null;

        Optional<User> userOptional = userRepository.findByEmail(email);
        if (userOptional.isPresent() && "wholesaler".equals(userOptional.get().getRole())) {
            return userOptional.get();
        }
        return null;
    }
}
