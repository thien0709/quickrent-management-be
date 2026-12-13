package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.enums.NotificationReferenceType;
import com.bxt.quickrent_management_be.dto.enums.NotificationType;
import com.bxt.quickrent_management_be.entities.Notification;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.entities.UserFcmToken;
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
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationPushService {

    private final ObjectProvider<FirebaseMessaging> firebaseMessagingProvider;
    private final UserFcmTokenRepository tokenRepo;
    private final NotificationRepository notificationRepo;
    private final UserRepository userRepo;

    private static final AndroidConfig ANDROID_HIGH =
            AndroidConfig.builder().setPriority(AndroidConfig.Priority.HIGH).build();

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
        } catch (IllegalArgumentException ignore) {}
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

        FirebaseMessaging firebaseMessaging = firebaseMessagingProvider.getIfAvailable();
        if (firebaseMessaging == null) {
            log.warn("[FCM] FirebaseMessaging is disabled/unavailable. Skipping push for user {}", userId);
            return;
        }

        List<UserFcmToken> tokens = tokenRepo.findAllByUserId(userId);
        if (tokens.isEmpty()) {
            log.info("[FCM] No tokens for user {}", userId);
            return;
        }

        List<String> rawTokens = tokens.stream().map(UserFcmToken::getFcmToken).toList();

        final int BATCH = 500;
        for (int i = 0; i < rawTokens.size(); i += BATCH) {
            List<String> chunk = rawTokens.subList(i, Math.min(i + BATCH, rawTokens.size()));

            var msg = com.google.firebase.messaging.MulticastMessage.builder()
                    .addAllTokens(chunk)
                    .putAllData(data)
                    .setAndroidConfig(ANDROID_HIGH)
                    .build();

            try {
                var resp = firebaseMessaging.sendEachForMulticast(msg);
                log.info("[FCM] Sent multicast user={} successCount={} failureCount={}",
                        userId, resp.getSuccessCount(), resp.getFailureCount());

                for (int idx = 0; idx < resp.getResponses().size(); idx++) {
                    var r = resp.getResponses().get(idx);
                    if (!r.isSuccessful() && r.getException() instanceof FirebaseMessagingException ex) {
                        if (ex.getMessagingErrorCode() == MessagingErrorCode.UNREGISTERED) {
                            String bad = chunk.get(idx);
                            tokenRepo.findAllByUserId(userId).stream()
                                    .filter(t -> bad.equals(t.getFcmToken()))
                                    .findFirst().ifPresent(tokenRepo::delete);
                            log.info("[FCM] Removed invalid token {}", bad);
                        }
                    }
                }
            } catch (FirebaseMessagingException e) {
                log.warn("[FCM] Multicast sending failed for user {}: {}", userId, e.getMessage(), e);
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
