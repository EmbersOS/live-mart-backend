package com.spring.livemart.controller;

import com.spring.livemart.model.User;
import com.spring.livemart.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/otp/request")
    public ResponseEntity<?> requestOtp(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        // Mock OTP sending
        System.out.println("OTP for " + email + ": 123456");
        return ResponseEntity.ok("OTP sent successfully");
    }

    @PostMapping("/otp/verify")
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        String otp = payload.get("otp");

        if ("123456".equals(otp)) {
            // Create or update user
            User user = userRepository.findByEmail(email).orElse(new User());
            user.setEmail(email);
            user.setRole("consumer"); // Default
            userRepository.save(user);
            return ResponseEntity.ok(user);
        }
        return ResponseEntity.badRequest().body("Invalid OTP");
    }
    
    // Google login redirect is handled by Spring Security OAuth2
    // But we need to handle the initial call from frontend if it's a custom endpoint
    // Frontend calls: http://localhost:8000/api/auth/google
    // We can redirect this to the standard OAuth2 authorization endpoint
    
    @GetMapping("/google")
    public void googleLogin(jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        System.out.println("DEBUG: Setting login_role to consumer");
        request.getSession().setAttribute("login_role", "consumer");
        response.sendRedirect("/oauth2/authorization/google");
    }

    @GetMapping("/google-retailer")
    public void googleRetailerLogin(jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        System.out.println("DEBUG: Setting login_role to retailer");
        request.getSession().setAttribute("login_role", "retailer");
        response.sendRedirect("/oauth2/authorization/google");
    }

    @GetMapping("/google-wholesaler")
    public void googleWholesalerLogin(jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        request.getSession().setAttribute("login_role", "wholesaler");
        response.sendRedirect("/oauth2/authorization/google");
    }
}
