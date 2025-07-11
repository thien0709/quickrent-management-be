package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.CloudinaryService;
import com.bxt.quickrent_management_be.services.UserService;
import com.cloudinary.Cloudinary;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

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
        u.setIsActive(true);
        return userRepo.save(u);

    }

    @Override
    public User editProfile(int id, User user, MultipartFile avatarFile) {
        User existingUser = userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        existingUser.setFullName(user.getFullName());
        existingUser.setPhone(user.getPhone());
        existingUser.setEmail(user.getEmail());

        if (avatarFile != null && !avatarFile.isEmpty()) {
            String uploadedUrl = cloudinaryService.uploadFile(avatarFile);
            existingUser.setAvatarUrl(uploadedUrl);
        }

        return userRepo.save(existingUser);
    }


    @Override
    public User authenticateForClient(String username, String password) {
        return null;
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