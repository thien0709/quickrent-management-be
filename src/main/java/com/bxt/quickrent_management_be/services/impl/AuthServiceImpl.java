package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.request.LoginRequest;
import com.bxt.quickrent_management_be.dto.request.LogoutRequest;
import com.bxt.quickrent_management_be.dto.response.LoginResponse;
import com.bxt.quickrent_management_be.entities.RefreshToken;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.UserMapper;
import com.bxt.quickrent_management_be.repositories.RefreshTokenRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.security.utils.JwtUtils;
import com.bxt.quickrent_management_be.security.utils.SecurityUtils;
import com.bxt.quickrent_management_be.services.AuthService;
import com.nimbusds.jwt.JWTClaimsSet;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    @Transactional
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

            JWTClaimsSet refreshClaims = JwtUtils.getClaimsFromToken(refreshToken);
            Instant now = Instant.now();
            Instant expiresAt = (refreshClaims != null && refreshClaims.getExpirationTime() != null)
                    ? refreshClaims.getExpirationTime().toInstant()
                    : now.plus(7, ChronoUnit.DAYS);

            RefreshToken storedToken = new RefreshToken();
            storedToken.setUser(user);
            storedToken.setTokenHash(JwtUtils.hashToken(refreshToken));
            storedToken.setExpiresAt(expiresAt);
            storedToken.setRevoked(Boolean.FALSE);
            storedToken.setCreatedAt(now);
            refreshTokenRepository.save(storedToken);

            LoginResponse response = this.userMapper.toLoginResponse(user);
            response.setAccessToken(accessToken);
            response.setRefreshToken(refreshToken);
            return response;
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.TOKEN_GENERATION_ERROR, "Lỗi tạo token đăng nhập");
        }
    }

    @Override
    public String refreshAccessToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new BusinessException(ErrorCode.TOKEN_VALIDATION_ERROR, "Invalid Authorization header.");
        }

        String refreshToken = authorizationHeader.substring(7);
        JWTClaimsSet claims;
        Long userId;
        try {
            claims = JwtUtils.getClaimsFromToken(refreshToken);
            if (claims == null || !JwtUtils.TOKEN_TYPE_REFRESH.equals(claims.getStringClaim("type"))) {
                throw new BusinessException(ErrorCode.TOKEN_VALIDATION_ERROR, "Refresh token is invalid or expired.");
            }
            userId = claims.getLongClaim("userId");
            if (userId == null) {
                throw new BusinessException(ErrorCode.TOKEN_VALIDATION_ERROR, "Invalid token: Missing userId claim.");
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.TOKEN_VALIDATION_ERROR, "Refresh token is invalid or expired.");
        }

        RefreshToken stored = refreshTokenRepository.findByTokenHash(JwtUtils.hashToken(refreshToken))
                .orElseThrow(() -> new BusinessException(ErrorCode.TOKEN_VALIDATION_ERROR, "Refresh token đã bị thu hồi hoặc không tồn tại."));

        if (Boolean.TRUE.equals(stored.getRevoked())
                || stored.getExpiresAt().isBefore(Instant.now())
                || !stored.getUser().getId().equals(userId)) {
            throw new BusinessException(ErrorCode.TOKEN_VALIDATION_ERROR, "Refresh token đã bị thu hồi hoặc hết hạn.");
        }

        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TOKEN_VALIDATION_ERROR, "Tài khoản không tồn tại hoặc đã bị xóa."));

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new BusinessException(ErrorCode.ACCOUNT_BLOCKED, "Tài khoản đã bị khóa.");
        }

        try {
            String role = user.getRole() != null ? user.getRole().name() : "USER";
            return JwtUtils.generateAccessToken(user.getUsername(), user.getId(), role);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.TOKEN_GENERATION_ERROR, "Lỗi tạo access token mới.");
        }
    }

    @Override
    @Transactional
    public void logout(LogoutRequest request, JwtPrincipal principal) {
        Long currentUserId = SecurityUtils.requireUserId(principal);
        Instant now = Instant.now();

        if (request != null && request.getRefreshToken() != null && !request.getRefreshToken().isBlank()) {
            String tokenHash = JwtUtils.hashToken(request.getRefreshToken().trim());
            RefreshToken stored = refreshTokenRepository.findByTokenHash(tokenHash)
                    .orElseThrow(() -> new BusinessException(ErrorCode.TOKEN_VALIDATION_ERROR, "Refresh token không hợp lệ."));

            SecurityUtils.assertOwnerOrAdmin(
                    principal,
                    stored.getUser().getId(),
                    "Bạn không có quyền thu hồi token của tài khoản khác."
            );

            if (!Boolean.TRUE.equals(stored.getRevoked())) {
                stored.setRevoked(Boolean.TRUE);
                stored.setRevokedAt(now);
                refreshTokenRepository.save(stored);
            }
            return;
        }

        refreshTokenRepository.revokeAllActiveByUserId(currentUserId, now);
    }
}
