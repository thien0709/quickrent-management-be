package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.entities.UserFcmToken;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.repositories.UserFcmTokenRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.FcmTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class FcmTokenServiceImpl implements FcmTokenService {

    private final UserFcmTokenRepository tokenRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void registerToken(Long userId, String fcmToken, String deviceInfo) {
        if (fcmToken == null || fcmToken.isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "FCM token không được để trống");
        }
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + userId));

        tokenRepository.findByUserAndFcmToken(user, fcmToken).orElseGet(() -> {
            UserFcmToken token = new UserFcmToken();
            token.setUser(user);
            token.setFcmToken(fcmToken);
            token.setDeviceInfo(deviceInfo);
            token.setCreatedAt(Instant.now());
            return tokenRepository.save(token);
        });
    }

    @Override
    @Transactional
    public void unregisterToken(Long userId, String fcmToken) {
        if (fcmToken == null || fcmToken.isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "FCM token không được để trống");
        }
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + userId));
        tokenRepository.findByUserAndFcmToken(user, fcmToken).ifPresent(tokenRepository::delete);
    }
}
