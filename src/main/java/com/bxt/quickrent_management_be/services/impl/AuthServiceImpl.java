package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.request.LoginRequest;
import com.bxt.quickrent_management_be.dto.response.LoginResponse;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.UserMapper;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.security.utils.JwtUtils;
import com.bxt.quickrent_management_be.services.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsernameAndDeletedAtIsNull(request.getUsername())
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS, "Tên đăng nhập hoặc mật khẩu không đúng"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS, "Tên đăng nhập hoặc mật khẩu không đúng");
        }

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new BusinessException(ErrorCode.ACCOUNT_BLOCKED, "Tài khoản đã bị khóa");
        }

        try {
            String role = user.getRole() != null ? user.getRole().name() : "USER";
            String accessToken = JwtUtils.generateAccessToken(user.getUsername(), user.getId(), role);
            String refreshToken = JwtUtils.generateRefreshToken(user.getUsername(), user.getId(), role);

            LoginResponse response = this.userMapper.toLoginResponse(user);
            response.setAccessToken(accessToken);
            response.setRefreshToken(refreshToken);
            return response;
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.TOKEN_GENERATION_ERROR, "Lỗi tạo token đăng nhập");
        }
    }
}
