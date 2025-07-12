package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.RegisterRequest;
import com.bxt.quickrent_management_be.entities.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface UserService {
    User getUserByUserName(String username);
    User addUser(User user);
    User editProfile(Integer id, RegisterRequest req);
    User authenticateForClient(String username, String password);
    List<User> getUsers(Map<String, String> params);
    boolean deleteUser(int id);
    User getUserById(int id);
    User blockUser(int userId);
    boolean changePassword(int userId, String oldPassword, String newPassword);
    List<User> findByRole(String role);
    Map<String, Long> getUserStatsByPeriod(String period, int year);
}
