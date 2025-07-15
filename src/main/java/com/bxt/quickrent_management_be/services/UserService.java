package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.reponse.RegisterResponse;
import com.bxt.quickrent_management_be.dto.request.RegisterRequest;
import com.bxt.quickrent_management_be.entities.User;

import java.util.List;
import java.util.Map;

public interface UserService {
    User getUserByUserName(String username);
    boolean addUser(RegisterRequest user);
    RegisterResponse editProfile(Long id, RegisterRequest req);
    User authenticateForClient(String username, String password);
    List<User> getUsers(Map<String, String> params);
    boolean deleteUser(Long id);
    User getUserById(Long id);
    User blockUser(Long userId);
    boolean changePassword(Long userId, String oldPassword, String newPassword);
    List<User> findByRole(String role);
}
