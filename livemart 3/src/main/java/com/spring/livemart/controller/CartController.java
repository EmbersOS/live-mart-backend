package com.spring.livemart.controller;

import com.spring.livemart.model.CartItem;
import com.spring.livemart.model.Product;
import com.spring.livemart.model.User;
import com.spring.livemart.repo.CartItemRepository;
import com.spring.livemart.repo.ProductRepo;
import com.spring.livemart.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    public CartController() {
        System.out.println("DEBUG: CartController instantiated");
    }

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepo productRepo;

    @Autowired
    private UserRepository userRepository;

    private User getMockUser() {
        return userRepository.findByEmail("test@example.com")
                .orElseGet(() -> {
                    User u = new User();
                    u.setEmail("test@example.com");
                    u.setName("Test User");
                    return userRepository.save(u);
                });
    }

    @GetMapping
    public ResponseEntity<?> getCart() {
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof org.springframework.security.authentication.AnonymousAuthenticationToken) {
            // return ResponseEntity.status(401).body("Unauthorized");
        }
        User user = getMockUser();
        List<CartItem> cart = cartItemRepository.findByUserId(user.getId());
        Map<String, Object> response = new HashMap<>();
        response.put("cart", cart);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<?> addToCart(@RequestBody Map<String, Object> payload) {
        System.err.println("DEBUG: addToCart called (STDERR)");
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        System.err.println("DEBUG: Auth object: " + auth);
        if (auth != null) {
            System.err.println("DEBUG: Is Authenticated: " + auth.isAuthenticated());
        }
        
        if (auth == null || !auth.isAuthenticated() || auth instanceof org.springframework.security.authentication.AnonymousAuthenticationToken) {
            System.out.println("DEBUG: Auth check failed - proceeding with Mock User");
            // return ResponseEntity.status(401).body("Unauthorized");
        }
        User user = getMockUser();
        Long productId = Long.valueOf(payload.get("product_id").toString());
        int quantity = Integer.parseInt(payload.get("quantity").toString());

        Product product = productRepo.findById(productId.intValue())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (quantity > 0 && product.getStockQuantity() <= 0) {
            return ResponseEntity.badRequest().body("Product is out of stock");
        }
        
        // Also check if requested quantity exceeds stock
        if (quantity > product.getStockQuantity()) {
             return ResponseEntity.badRequest().body("Requested quantity exceeds available stock");
        }

        Optional<CartItem> existingItem = cartItemRepository.findByUserAndProduct(user, product);
        int currentCartQuantity = existingItem.map(CartItem::getQuantity).orElse(0);

        if (quantity > 0 && currentCartQuantity + quantity > product.getStockQuantity()) {
             return ResponseEntity.badRequest().body("Requested quantity exceeds available stock");
        }
        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
            if (item.getQuantity() <= 0) {
                cartItemRepository.delete(item);
            } else {
                cartItemRepository.save(item);
            }
        } else if (quantity > 0) {
            CartItem newItem = new CartItem();
            newItem.setUser(user);
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            cartItemRepository.save(newItem);
        }

        return getCart();
    }

    @DeleteMapping("/{productId}")
    @Transactional
    public ResponseEntity<?> removeFromCart(@PathVariable Long productId) {
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof org.springframework.security.authentication.AnonymousAuthenticationToken) {
            // return ResponseEntity.status(401).body("Unauthorized");
        }
        User user = getMockUser();
        Product product = productRepo.findById(productId.intValue())
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        cartItemRepository.deleteByUserAndProduct(user, product);
        return ResponseEntity.ok().build();
    }
}
