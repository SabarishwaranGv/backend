package com.matrimony.auth_service.controller;

import com.matrimony.auth_service.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@RestController // Updated to RestController to serve pure data endpoints to your Angular app
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        if (credentials == null || !credentials.containsKey("username") || !credentials.containsKey("password")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                 .body(Map.of("error", "Bad Request", "message", "Missing username or password!"));
        }

        String username = credentials.get("username").trim();
        String password = credentials.get("password").trim();

        log.info("Processing login transaction request sequence for user: {}", username);

        try {
            // Communications bound directly via your API Gateway boundary matrix mapping on port 9090
            String userUrl = "http://localhost:9090/user-service/api/users/internal/profile/" + username;
            Map<?, ?> user = restTemplate.getForObject(userUrl, Map.class);

            if (user != null && user.containsKey("password")) {
                String storedPassword = (String) user.get("password");

                boolean matched = false;
                // Gracefully handles both secure BCrypt hashes and legacy database plain text values
                if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$")) {
                    matched = passwordEncoder.matches(password, storedPassword);
                } else {
                    matched = storedPassword.equals(password);
                }

                if (matched) {
                    String token = jwtUtil.generateToken(username);
                    log.info("Authentication token generated successfully for user: {}", username);
                    return ResponseEntity.ok(Map.of("token", token, "username", username));
                }
            }

            log.warn("Authentication challenge rejected for user: {}", username);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                 .body(Map.of("error", "Unauthorized", "message", "Invalid Username or Password!"));

        } catch (Exception e) {
            log.error("Critical authentication boundary exception processing user {}: {}", username, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body(Map.of("error", "Internal Server Error", "message", "Error connecting to User Service or Gateway"));
        }
    }
}