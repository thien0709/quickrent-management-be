package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.services.AuthService;
import com.bxt.quickrent_management_be.dto.reponse.LoginResponse;
import com.bxt.quickrent_management_be.dto.request.LoginRequest;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public LoginResponse login(LoginRequest request) throws Exception {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Sai mật khẩu");
        }

        String token = JwtUtils.generateToken(user.getUsername());

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUsername(user.getUsername());
        response.setRole(user.getRole());
        return response;
    }
}
