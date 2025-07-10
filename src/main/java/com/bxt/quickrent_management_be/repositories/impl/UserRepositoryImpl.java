package com.bxt.quickrent_management_be.repositories.impl;

import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Repository
@Transactional
public class UserRepositoryImpl implements UserRepository {

    @Autowired
    private LocalSessionFactoryBean factory;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public User getUserByUserName(String username){
        return null;
    }

    @Override
    public User getUserById(int id) {
        return null;
    }

    @Override
    public User addUser(User u) {
        return null;
    }

    @Override
    public boolean authenticate(String username, String password) {
        return false;
    }

    @Override
    public User authenticateForClient(String username, String password) {
        return null;
    }

    @Override
    public User editProfile(User user) {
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
    public List<User> findByRole(String role) {
        return List.of();
    }

    @Override
    public List<Object[]> getUserStatsByPeriod(String period, int year) {
        return List.of();
    }
}
