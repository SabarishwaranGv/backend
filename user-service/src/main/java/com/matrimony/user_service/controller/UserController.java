package com.matrimony.user_service.controller;

import com.matrimony.user_service.dto.UserDTO;
import com.matrimony.user_service.service.UserService;
import com.matrimony.user_service.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User Management", description = "Endpoints for Profile Management and Registration")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @Operation(summary = "Get Public Profile", description = "Returns sanitized user data (UserDTO) for the UI")
    @GetMapping("/profile/{username}")
    public ResponseEntity<UserDTO> getUserByUsername(@PathVariable String username) {
        log.info("PUBLIC GET /api/users/profile/{}", username);
        UserDTO dto = userService.getUserByUsername(username);
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Internal User Data", description = "Returns raw Entity including sensitive data. Used for Inter-service communication.")
    @GetMapping("/internal/profile/{username}")
    public ResponseEntity<User> getInternalUser(@PathVariable String username) {
        log.info("INTERNAL GET /api/users/internal/profile/{}", username);
        User user = userService.getRawUserByUsername(username);
        return ResponseEntity.ok(user);
    }

    @Operation(summary = "Register User", description = "Registers a new user with photo and bio PDF support")
    @PostMapping(value = "/register", consumes = {"multipart/form-data"})
    public ResponseEntity<String> register(
            @RequestParam("username")   String username,
            @RequestParam("password")   String password,
            @RequestParam("fullName")   String fullName,
            @RequestParam("gender")     String gender,
            @RequestParam("age")        int age,
            @RequestParam("occupation") String occupation,
            @RequestParam("city")       String city,
            @RequestParam("interests")  String interests,
            @RequestParam(value = "phone",  required = false) String phone,
            @RequestParam(value = "photo",  required = false) MultipartFile photoFile,
            @RequestParam(value = "bioPdf", required = false) MultipartFile pdfFile) {

        log.info("Processing multipart registration request sequence for username: {}", username);
        String result = userService.registerUser(username, password, fullName,
                gender, age, occupation, city, interests, phone, photoFile, pdfFile);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Get All Users", description = "Returns a list of all UserDTOs. Primarily used by Match-Service.")
    @GetMapping("/all")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        log.info("GET /api/users/all — requested by match-service");
        return ResponseEntity.ok(userService.getAllUsers());
    }
}