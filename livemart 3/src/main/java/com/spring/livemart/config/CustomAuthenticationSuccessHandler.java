package com.spring.livemart.config;

import com.spring.livemart.model.User;
import com.spring.livemart.repo.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
        String email = oauth2User.getAttribute("email");
        
        HttpSession session = request.getSession();
        String role = (String) session.getAttribute("login_role");
        System.out.println("DEBUG: SuccessHandler - Email: " + email + ", Role from Session: " + role);
        
        if (role == null) {
            System.out.println("DEBUG: Role is null, defaulting to consumer");
            role = "consumer"; // Default fallback
        }

        Optional<User> userOptional = userRepository.findByEmail(email);
        User user;
        if (userOptional.isPresent()) {
            user = userOptional.get();
            // Optional: Update role if needed, or keep existing. 
            // For now, let's update it if they explicitly logged in as a different role
            // But be careful not to downgrade a retailer to consumer accidentally if they just clicked generic login
            // Let's only update if the new role is 'retailer' or 'wholesaler' and current is 'consumer'
            if (!"consumer".equals(role)) {
                System.out.println("DEBUG: Updating user role to " + role);
                user.setRole(role);
                userRepository.save(user);
            }
        } else {
            System.out.println("DEBUG: Creating new user with role " + role);
            user = new User();
            user.setEmail(email);
            user.setRole(role);
            userRepository.save(user);
        }

        response.sendRedirect("http://localhost:5173/login/success");
    }
}
