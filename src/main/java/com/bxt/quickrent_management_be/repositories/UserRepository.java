package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.entities.User;

import java.util.List;
import java.util.Map;

public interface UserRepository {
    User getUserByUserName(String username);
    User getUserById(int id);
    User addUser(User u);
    boolean authenticate(String username, String password);
    User authenticateForClient(String username, String password);
    User editProfile(User user);
    List<User> getUsers(Map<String, String> params);
    boolean deleteUser(int id);
    List<User> findByRole(String role);
    List<Object[]> getUserStatsByPeriod(String period, int year);
}
