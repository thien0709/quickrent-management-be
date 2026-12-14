package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.request.NotificationRequest;
import com.bxt.quickrent_management_be.entities.Notification;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.NotificationMapper;
import com.bxt.quickrent_management_be.repositories.NotificationRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.security.utils.SecurityUtils;
import com.bxt.quickrent_management_be.services.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public Notification createNotification(NotificationRequest notificationRequest) {
        User user = userRepository.findByIdAndDeletedAtIsNull(notificationRequest.getUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + notificationRequest.getUserId()));
        Notification notification = notificationMapper.toEntity(notificationRequest);
        notification.setUser(user);
        notification.setCreatedAt(Instant.now());
        notification.setIsRead(Boolean.FALSE);
        return notificationRepository.save(notification);
    }

    @Override
    @Transactional
    public Notification updateNotificationStatus(Long id, Boolean isRead) {
        Notification notification = findNotificationById(id);
        notification.setIsRead(isRead);
        return notificationRepository.save(notification);
    }

    @Override
    @Transactional
    public Notification updateNotificationStatus(Long id, Boolean isRead, JwtPrincipal principal) {
        Notification notification = findNotificationById(id);
        SecurityUtils.assertOwnerOrAdmin(
                principal,
                notification.getUser().getId(),
                "Bạn không có quyền cập nhật thông báo của người khác"
        );
        notification.setIsRead(isRead);
        return notificationRepository.save(notification);
    }

    @Override
    public Notification getNotificationById(Long id) {
        return findNotificationById(id);
    }

    @Override
    public Notification getNotificationById(Long id, JwtPrincipal principal) {
        Notification notification = findNotificationById(id);
        SecurityUtils.assertOwnerOrAdmin(
                principal,
                notification.getUser().getId(),
                "Bạn không có quyền xem thông báo của người khác"
        );
        return notification;
    }

    @Override
    @Transactional
    public void deleteNotification(Long id) {
        Notification notification = findNotificationById(id);
        notificationRepository.delete(notification);
    }

    @Override
    @Transactional
    public void sendNotification(Notification notification) {
        notificationRepository.save(notification);
    }

    @Override
    @Transactional
    public void markAsRead(Long id) {
        updateNotificationStatus(id, Boolean.TRUE);
    }

    @Override
    @Transactional
    public void markAsUnread(Long id) {
        updateNotificationStatus(id, Boolean.FALSE);
    }

    @Override
    public List<Notification> getNotificationsByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + userId));
        return notificationRepository.findByUser(user);
    }

    @Override
    public List<Notification> getNotificationsByUserId(Long userId, JwtPrincipal principal) {
        SecurityUtils.assertOwnerOrAdmin(
                principal,
                userId,
                "Bạn không có quyền xem danh sách thông báo của người khác"
        );
        return getNotificationsByUserId(userId);
    }

    private Notification findNotificationById(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOTIFICATION_NOT_FOUND, "Notification not found with id: " + id));
    }
}
