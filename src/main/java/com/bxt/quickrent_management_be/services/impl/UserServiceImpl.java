package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.request.RegisterRequest;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.CloudinaryService;
import com.bxt.quickrent_management_be.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository userRepo;
    @Autowired
    private CloudinaryService cloudinaryService;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public User getUserByUserName(String username) {
        return null;
    }

    @Override
    public User addUser(User u) {
        u.setPassword(passwordEncoder.encode(u.getPassword()));
        u.setCreatedAt(Instant.now());
        u.setActive(true);
        return userRepo.save(u);

    }
    public User editProfile(Integer id, RegisterRequest req) {
        // 1. Lấy user từ DB
        User user = userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 2. Cập nhật từng field nếu được gửi lên
        if (req.getUsername() != null && !req.getUsername().isBlank()) {
            user.setUsername(req.getUsername());
        }

        if (req.getEmail() != null && !req.getEmail().isBlank()) {
            user.setEmail(req.getEmail());
        }

        if (req.getFullName() != null && !req.getFullName().isBlank()) {
            user.setFullName(req.getFullName());
        }

        if (req.getPhone() != null && !req.getPhone().isBlank()) {
            user.setPhone(req.getPhone());
        }

        // 3. Xử lý avatar (nếu có)
        if (req.getAvatar() != null && !req.getAvatar().isEmpty()) {
            String savedPath = cloudinaryService.uploadFile(req.getAvatar());
            user.setAvatarUrl(savedPath);
        }

        // 4. Lưu lại
        return userRepo.save(user);
    }



    @Override
    public User authenticateForClient(String username, String password) {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        return user;
    }

    @Override
    public List<User> getUsers(Map<String, String> params) {
        return List.of();
    }

    @Override
    public boolean deleteUser(int id) {
        return false;
    }

    @Override
    public User getUserById(int id) {
        return null;
    }

    @Override
    public User blockUser(int userId) {
        return null;
    }

    @Override
    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        return false;
    }

    @Override
    public List<User> findByRole(String role) {
        return List.of();
    }

    @Override
    public Map<String, Long> getUserStatsByPeriod(String period, int year) {
        return Map.of();
    }
}