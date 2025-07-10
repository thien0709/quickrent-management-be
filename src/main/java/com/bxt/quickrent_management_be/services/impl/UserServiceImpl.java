package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.UserService;
import com.cloudinary.Cloudinary;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository userRepo;
    @Autowired
    private Cloudinary cloudinary;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public User getUserByUserName(String username) {
        return null;
    }

    @Override
    public boolean addUser(User user) {
        return false;
    }

    @Override
    public User editProfile(int id, User user) {
        return null;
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
    public User updateAvatar(int userId, MultipartFile file) {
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