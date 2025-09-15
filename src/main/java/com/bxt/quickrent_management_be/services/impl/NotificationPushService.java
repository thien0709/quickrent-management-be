package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.enums.NotificationReferenceType;
import com.bxt.quickrent_management_be.dto.enums.NotificationType; // <— enum của bạn
import com.bxt.quickrent_management_be.entities.Notification;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.repositories.NotificationRepository;
import com.bxt.quickrent_management_be.repositories.UserFcmTokenRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.google.firebase.messaging.AndroidConfig;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.MessagingErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationPushService {

    private final FirebaseMessaging firebaseMessaging;
    private final UserFcmTokenRepository tokenRepo;
    private final NotificationRepository notificationRepo;
    private final UserRepository userRepo;

    @Transactional
    public void notifyUser(Long userId,
                           NotificationType type,
                           String title,
                           String body,
                           String referenceType,
                           Long referenceId) {

        Notification n = new Notification();
        User u = userRepo.getReferenceById(userId);
        n.setUser(u);
        n.setNotificationType(type);
        n.setTitle(title);
        n.setMessage(body);


        try {
            if (referenceType != null && !referenceType.isBlank()) {
                n.setReferenceType(NotificationReferenceType.valueOf(referenceType));
            }
        } catch (IllegalArgumentException ignore) {
        }
        n.setReferenceId(referenceId);
        n.setIsRead(false);
        n.setCreatedAt(Instant.now());
        notificationRepo.save(n);

        Map<String, String> data = new HashMap<>();
        data.put("notification_type", type.name());
        if (title != null)         data.put("title", title);
        if (body != null)          data.put("message", body);
        if (referenceType != null) data.put("reference_type", referenceType);
        if (referenceId != null)   data.put("reference_id", String.valueOf(referenceId));

        var tokens = tokenRepo.findAllByUserId(userId);
        if (tokens.isEmpty()) {
            log.info("[FCM] No tokens for user {}", userId);
            return;
        }

        for (var t : tokens) {
            try {
                Message msg = Message.builder()
                        .setToken(t.getFcmToken())
                        .putAllData(data)
                        .setAndroidConfig(AndroidConfig.builder()
                                .setPriority(AndroidConfig.Priority.HIGH)
                                .build())
                        .build();

                String msgId = firebaseMessaging.send(msg);
                log.info("[FCM] Sent to user {} token {} -> msgId {}", userId, t.getFcmToken(), msgId);

            } catch (FirebaseMessagingException ex) {
                log.warn("[FCM] send failed token={} code={}", t.getFcmToken(), ex.getMessagingErrorCode(), ex);
                if (ex.getMessagingErrorCode() == MessagingErrorCode.UNREGISTERED) {
                    // token đã hết hạn/hỏng -> xoá
                    tokenRepo.delete(t);
                }
            }
        }
    }

    @Transactional
    public void notifyUsers(List<Long> userIds,
                            NotificationType type,
                            String title,
                            String body,
                            String referenceType,
                            Long referenceId) {
        for (Long uid : userIds) {
            notifyUser(uid, type, title, body, referenceType, referenceId);
        }
    }
}
