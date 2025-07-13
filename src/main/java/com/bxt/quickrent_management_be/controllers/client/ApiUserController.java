package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.reponse.LoginResponse;
import com.bxt.quickrent_management_be.dto.request.LoginRequest;
import com.bxt.quickrent_management_be.dto.request.RegisterRequest;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.services.CloudinaryService;
import com.bxt.quickrent_management_be.services.UserService;
import com.bxt.quickrent_management_be.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiUserController {

    @Autowired
    private UserService userService;
    @Autowired
    private CloudinaryService cloudinarySer;

    // Register user
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@ModelAttribute RegisterRequest req) {
        try {
            // Upload avatar nếu có
            String avatarUrl = null;
            MultipartFile avatar = req.getAvatar();
            if (avatar != null && !avatar.isEmpty()) {
                avatarUrl = cloudinarySer.uploadFile(avatar);
            }

            // Tạo User entity
            User user = new User();
            user.setUsername(req.getUsername());
            user.setEmail(req.getEmail());
            user.setPassword(req.getPassword());
            user.setFullName(req.getFullName());
            user.setPhone(req.getPhone());
            user.setRole(req.getRole());
            user.setAvatarUrl(avatarUrl);

            User result = userService.addUser(user);

            if (result != null)
                return ResponseEntity.ok(Map.of("message", "User registered successfully"));
            else
                return ResponseEntity.badRequest().body(Map.of("error", "Registration failed"));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "Internal server error"));
        }
    }
    // Update user profile
    @PutMapping("/users/{id}/profile")
    public ResponseEntity<?> updateProfile(
            @PathVariable Long id,
            @ModelAttribute RegisterRequest request) {

        User updatedUser = userService.editProfile(id, request);
        return ResponseEntity.ok(updatedUser);
    }
    // Login user
    @PostMapping("/login")
    public ResponseEntity<?> login(@ModelAttribute LoginRequest request) {
        try {
            User user = userService.authenticateForClient(request.getUsername(), request.getPassword());
            String token = JwtUtils.generateToken(user.getUsername());
            LoginResponse loginResponse = new LoginResponse();
            loginResponse.setToken(token);
            loginResponse.setUsername(user.getUsername());
            loginResponse.setRole(user.getRole());
            return ResponseEntity.ok(loginResponse);

        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", ex.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Login failed"));
        }
    }




}
