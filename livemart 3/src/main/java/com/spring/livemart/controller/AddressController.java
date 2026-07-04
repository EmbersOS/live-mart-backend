package com.spring.livemart.controller;

import com.spring.livemart.model.Address;
import com.spring.livemart.model.User;
import com.spring.livemart.repo.AddressRepository;
import com.spring.livemart.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private UserRepository userRepository;

    private User getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return null;

        String email = null;
        if (auth.getPrincipal() instanceof OAuth2User) {
            email = ((OAuth2User) auth.getPrincipal()).getAttribute("email");
        }

        if (email == null) return null;

        return userRepository.findByEmail(email).orElse(null);
    }

    @GetMapping
    public ResponseEntity<?> getAddresses() {
        User user = getAuthenticatedUser();
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        
        List<Address> addresses = addressRepository.findByUserId(user.getId());
        Map<String, Object> response = new HashMap<>();
        response.put("addresses", addresses);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<?> addAddress(@RequestBody Address address) {
        User user = getAuthenticatedUser();
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        address.setUser(user);
        Address saved = addressRepository.save(address);
        return ResponseEntity.ok(saved);
    }
}
