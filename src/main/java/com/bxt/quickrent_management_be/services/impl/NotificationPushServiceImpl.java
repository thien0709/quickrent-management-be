package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.common.events.NotificationPushEvent;
import com.bxt.quickrent_management_be.dto.enums.NotificationReferenceType;
import com.bxt.quickrent_management_be.dto.enums.NotificationType;
import com.bxt.quickrent_management_be.entities.Notification;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.entities.UserFcmToken;
import com.bxt.quickrent_management_be.repositories.NotificationRepository;
import com.bxt.quickrent_management_be.repositories.UserFcmTokenRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.NotificationPushService;
import com.google.firebase.messaging.AndroidConfig;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.MessagingErrorCode;
import com.google.firebase.messaging.MulticastMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationPushServiceImpl implements NotificationPushService {

    private final ObjectProvider<FirebaseMessaging> firebaseMessagingProvider;
    private final UserFcmTokenRepository tokenRepo;
    private final NotificationRepository notificationRepo;
    private final UserRepository userRepo;
    private final ApplicationEventPublisher eventPublisher;

    private static final AndroidConfig ANDROID_HIGH =
            AndroidConfig.builder().setPriority(AndroidConfig.Priority.HIGH).build();

    @Override
    @Transactional
    public void notifyUser(Long userId,
                           NotificationType type,
                           String title,
                           String body,
                           NotificationReferenceType referenceType,
                           Long referenceId) {
        Notification n = new Notification();
        User u = userRepo.getReferenceById(userId);
        n.setUser(u);
        n.setNotificationType(type);
        n.setTitle(title);
        n.setMessage(body);
        n.setReferenceType(referenceType);
        n.setReferenceId(referenceId);
        n.setIsRead(false);
        n.setCreatedAt(Instant.now());
        notificationRepo.save(n);

        eventPublisher.publishEvent(new NotificationPushEvent(
                userId,
                type,
                title,
                body,
                referenceType != null ? referenceType.name() : null,
                referenceId
        ));
    }

    @Override
    @Transactional
    public void notifyUser(Long userId,
                           NotificationType type,
                           String title,
                           String body,
                           String referenceType,
                           Long referenceId) {
        NotificationReferenceType parsedType = null;
        if (referenceType != null && !referenceType.isBlank()) {
            try {
                parsedType = NotificationReferenceType.valueOf(referenceType.trim().toUpperCase());
            } catch (IllegalArgumentException ex) {
                log.debug("[FCM] Ignoring unknown referenceType '{}'", referenceType);
            }
        }
        notifyUser(userId, type, title, body, parsedType, referenceId);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void dispatchFcmPush(NotificationPushEvent event) {
        Long userId = event.userId();
        FirebaseMessaging firebaseMessaging = firebaseMessagingProvider.getIfAvailable();
        if (firebaseMessaging == null) {
            log.debug("[FCM] FirebaseMessaging is disabled/unavailable. Skipping push for user {}", userId);
            return;
        }

        List<UserFcmToken> tokens = tokenRepo.findAllByUserId(userId);
        if (tokens.isEmpty()) {
            log.debug("[FCM] No tokens for user {}", userId);
            return;
        }

        Map<String, String> data = new HashMap<>();
        data.put("notification_type", event.type().name());
        if (event.title() != null) data.put("title", event.title());
        if (event.body() != null) data.put("message", event.body());
        if (event.referenceType() != null) data.put("reference_type", event.referenceType());
        if (event.referenceId() != null) data.put("reference_id", String.valueOf(event.referenceId()));

        List<String> rawTokens = tokens.stream().map(UserFcmToken::getFcmToken).toList();
        List<String> invalidTokens = new ArrayList<>();

        final int batchSize = 500;
        for (int i = 0; i < rawTokens.size(); i += batchSize) {
            List<String> chunk = rawTokens.subList(i, Math.min(i + batchSize, rawTokens.size()));

            MulticastMessage msg = MulticastMessage.builder()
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
                            invalidTokens.add(chunk.get(idx));
                        }
                    }
                }
            } catch (FirebaseMessagingException e) {
                log.warn("[FCM] Multicast sending failed for user {}: {}", userId, e.getMessage(), e);
            }
        }

        if (!invalidTokens.isEmpty()) {
            tokenRepo.deleteByUserIdAndFcmTokenIn(userId, invalidTokens);
            log.info("[FCM] Removed {} invalid token(s) in batch for user {}", invalidTokens.size(), userId);
        }
    }

    @Override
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
