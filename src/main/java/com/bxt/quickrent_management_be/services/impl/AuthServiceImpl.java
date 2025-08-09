package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.UserMapper;
import com.bxt.quickrent_management_be.services.AuthService;
import com.bxt.quickrent_management_be.dto.reponse.LoginResponse;
import com.bxt.quickrent_management_be.dto.request.LoginRequest;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.AbstractAuditable_;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserMapper  userMapper;

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS, "Tên đăng nhập hoặc mật khẩu không đúng"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS, "Tên đăng nhập hoặc mật khẩu không đúng");
        }

        if (!user.getIsActive()) {
            throw new BusinessException(ErrorCode.ACCOUNT_BLOCKED, "Tài khoản đã bị khóa");
        }

        try {
            String access_token = JwtUtils.generateAccessToken(user.getUsername());
            String refresh_token = JwtUtils.generateRefreshToken(user.getUsername());

            LoginResponse response = this.userMapper.toLoginResponse(user);
            response.setAccessToken(access_token);
            response.setRefreshToken(refresh_token);
            return response;
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.TOKEN_GENERATION_ERROR, "Lỗi tạo token đăng nhập");
        }
    }

}
