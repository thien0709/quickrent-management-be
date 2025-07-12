package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.RegisterRequest;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.services.CloudinaryService;
import com.bxt.quickrent_management_be.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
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

    @PutMapping("/users/{id}/profile")
    public ResponseEntity<?> updateProfile(
            @PathVariable Integer id,
            @ModelAttribute RegisterRequest request) {

        // Gọi tầng service để xử lý cập nhật
        User updatedUser = userService.editProfile(id, request);

        // Có thể map về DTO trước khi trả
        return ResponseEntity.ok(updatedUser);
    }



}
