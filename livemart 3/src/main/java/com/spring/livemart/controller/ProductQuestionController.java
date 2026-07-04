package com.spring.livemart.controller;

import com.spring.livemart.model.Product;
import com.spring.livemart.model.ProductQuestion;
import com.spring.livemart.model.User;
import com.spring.livemart.repo.UserRepository;
import com.spring.livemart.service.ProductQuestionService;
import com.spring.livemart.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class ProductQuestionController {

    @Autowired
    private ProductQuestionService questionService;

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

    @GetMapping("/products/{productId}/questions")
    public ResponseEntity<List<ProductQuestion>> getQuestions(@PathVariable int productId) {
        List<ProductQuestion> questions = questionService.getQuestionsByProductId(productId);
        return ResponseEntity.ok(questions);
    }

    @PostMapping("/products/{productId}/questions")
    public ResponseEntity<?> createQuestion(@PathVariable int productId, @RequestBody Map<String, String> payload) {
        try {
            String questionText = payload.get("question");
            if (questionText == null || questionText.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Question is required");
            }

            User user = getMockUser();
            Product product = productService.getProductById(productId);
            if (product == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product not found");
            }

            ProductQuestion question = new ProductQuestion();
            question.setProduct(product);
            question.setUser(user);
            question.setQuestion(questionText);

            ProductQuestion savedQuestion = questionService.createQuestion(question);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedQuestion);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error creating question: " + e.getMessage());
        }
    }

    @PostMapping("/questions/{questionId}/answer")
    public ResponseEntity<?> answerQuestion(@PathVariable Long questionId, @RequestBody Map<String, String> payload) {
        try {
            String answerText = payload.get("answer");
            if (answerText == null || answerText.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Answer is required");
            }

            // In a real app, we would check if the user is the retailer of the product
            // For now, we allow any user (mock user) to answer for testing
            
            ProductQuestion updatedQuestion = questionService.answerQuestion(questionId, answerText);
            if (updatedQuestion != null) {
                return ResponseEntity.ok(updatedQuestion);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Question not found");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error answering question: " + e.getMessage());
        }
    }
}
