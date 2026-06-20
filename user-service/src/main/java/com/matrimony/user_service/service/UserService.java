package com.matrimony.user_service.service;

import com.matrimony.user_service.dto.UserDTO;
import com.matrimony.user_service.entity.User;
import com.matrimony.user_service.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    public String registerUser(String username, String password, String fullName,
                               String gender, int age, String occupation,
                               String city, String interests, String phone,
                               MultipartFile photoFile, MultipartFile pdfFile) {

        log.info("Registration request received for username: {}", username);

        if (userRepository.findByUsername(username).isPresent()) {
            log.warn("Registration failed — email already exists: {}", username);
            throw new IllegalArgumentException("Error: Email already registered!");
        }

        String uploadDir = System.getProperty("user.dir") + File.separator + "uploads" + File.separator;
        new File(uploadDir).mkdirs();

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password)); 
        user.setFullName(fullName);
        user.setGender(gender);
        user.setAge(age);
        user.setOccupation(occupation);
        user.setCity(city);
        user.setInterests(interests);
        user.setPhone(phone);

        try {
            if (photoFile != null && !photoFile.isEmpty()) {
                String photoName = System.currentTimeMillis() + "_" + photoFile.getOriginalFilename();
                photoFile.transferTo(new File(uploadDir + photoName));
                user.setPhoto(photoName);
                log.info("Photo uploaded for user {}: {}", username, photoName);
            }
            if (pdfFile != null && !pdfFile.isEmpty()) {
                String pdfName = "BIO_" + System.currentTimeMillis() + "_" + pdfFile.getOriginalFilename();
                pdfFile.transferTo(new File(uploadDir + pdfName));
                user.setBioPdf(pdfName);
                log.info("Bio PDF uploaded for user {}: {}", username, pdfName);
            }
        } catch (Exception e) {
            log.error("File upload error for user {}: {}", username, e.getMessage());
            throw new RuntimeException("File upload failed: " + e.getMessage());
        }

        userRepository.save(user);
        log.info("User registered successfully: {}", username);
        return "Registration Successful";
    }

    public UserDTO getUserByUsername(String username) {
        log.info("Fetching profile DTO for username: {}", username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        return mapToDTO(user);
    }

    public User getRawUserByUsername(String username) {
        log.info("Internal raw user lookup for authentication: {}", username);
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }

    public List<UserDTO> getAllUsers() {
        log.info("Fetching all users for match processing");
        return userRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private UserDTO mapToDTO(User user) {
        return new UserDTO(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                user.getGender(),
                user.getAge(),
                user.getOccupation(),
                user.getCity(),
                user.getInterests(),
                user.getPhone(),
                user.getPhoto(),
                user.getBioPdf()
        );
    }
}