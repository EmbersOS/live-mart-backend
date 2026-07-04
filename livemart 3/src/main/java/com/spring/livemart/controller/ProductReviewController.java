package com.spring.livemart.controller;

import com.spring.livemart.model.Product;
import com.spring.livemart.model.ProductReview;
import com.spring.livemart.model.User;
import com.spring.livemart.repo.UserRepository;
import com.spring.livemart.service.ProductReviewService;
import com.spring.livemart.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin
public class ProductReviewController {

    @Autowired
    private ProductReviewService reviewService;

    @Autowired
    private ProductService productService;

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

    @GetMapping("/{productId}")
    public ResponseEntity<List<ProductReview>> getReviews(@PathVariable int productId) {
        List<ProductReview> reviews = reviewService.getReviewsByProductId(productId);
        return ResponseEntity.ok(reviews);
    }

    @PostMapping
    public ResponseEntity<?> createReview(@RequestBody Map<String, Object> payload) {
        try {
            int productId = Integer.parseInt(payload.get("product_id").toString());
            int rating = Integer.parseInt(payload.get("rating").toString());
            String comment = payload.get("comment").toString();

            User user = getMockUser();
            Product product = productService.getProductById(productId);
            if (product == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product not found");
            }

            ProductReview review = new ProductReview();
            review.setProduct(product);
            review.setUser(user);
            review.setRating(rating);
            review.setComment(comment);

            ProductReview savedReview = reviewService.createReview(review);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedReview);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error creating review: " + e.getMessage());
        }
    }
}
