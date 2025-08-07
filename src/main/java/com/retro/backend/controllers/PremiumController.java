package com.retro.backend.controllers;

import com.retro.backend.models.User;
import com.retro.backend.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/premium")
@AllArgsConstructor
public class PremiumController {

    private final UserRepository userRepository;

    @GetMapping("/price")
    public ResponseEntity<?> getPremiumPrice() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String country = user.getCountry();
        Map<String, Object> response = new HashMap<>();

        if ("IN".equalsIgnoreCase(country)) {
            response.put("price", 10);
            response.put("currency", "INR");
        } else {
            response.put("price", 1);
            response.put("currency", "USD");
        }

        return ResponseEntity.ok(response);
    }
}