package com.bxt.quickrent_management_be.services;

public interface FcmTokenService {
    void registerToken(Long userId, String fcmToken, String deviceInfo);
    void unregisterToken(Long userId, String fcmToken);
}
