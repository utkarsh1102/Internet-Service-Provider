package com.example.isp.controller;

import com.example.isp.model.User;
import com.example.isp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;

@RestController
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/api/auth/role")
    public Map<String, String> getCurrentUserRole() {
        // 1. Get the username of the person who just logged in
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        // 2. Look them up in the database
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 3. Return their role ("ADMIN" or "CUSTOMER")
        return Collections.singletonMap("role", user.getRole());
    }
}