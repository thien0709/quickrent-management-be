package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.common.utils.EnumUtils;
import com.bxt.quickrent_management_be.common.utils.PaginationUtils;
import com.bxt.quickrent_management_be.dto.enums.NotificationReferenceType;
import com.bxt.quickrent_management_be.dto.enums.NotificationType;
import com.bxt.quickrent_management_be.dto.request.NotificationRequest;
import com.bxt.quickrent_management_be.dto.response.NotificationResponse;
import com.bxt.quickrent_management_be.dto.response.PageResponse;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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
        NotificationType type = EnumUtils.parseOrThrow(
                NotificationType.class, notificationRequest.getNotificationType(), ErrorCode.INVALID_REQUEST);
        NotificationReferenceType refType = null;
        if (notificationRequest.getReferenceType() != null && !notificationRequest.getReferenceType().isBlank()) {
            refType = EnumUtils.parseOrThrow(
                    NotificationReferenceType.class, notificationRequest.getReferenceType(), ErrorCode.INVALID_REQUEST);
        }

        Notification notification = notificationMapper.toEntity(notificationRequest);
        notification.setUser(user);
        notification.setNotificationType(type);
        notification.setReferenceType(refType);
        notification.setCreatedAt(Instant.now());
        notification.setIsRead(Boolean.FALSE);
        return notificationRepository.save(notification);
    }

    @Override
    @Transactional
    public NotificationResponse createNotificationResponse(NotificationRequest notificationRequest) {
        return notificationMapper.toResponse(createNotification(notificationRequest));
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
    @Transactional
    public NotificationResponse updateNotificationStatusResponse(Long id, Boolean isRead, JwtPrincipal principal) {
        return notificationMapper.toResponse(updateNotificationStatus(id, isRead, principal));
    }

    @Override
    @Transactional
    public NotificationResponse markAsReadResponse(Long id, JwtPrincipal principal) {
        return notificationMapper.toResponse(updateNotificationStatus(id, Boolean.TRUE, principal));
    }

    @Override
    @Transactional
    public int markAllAsRead(JwtPrincipal principal) {
        Long userId = SecurityUtils.requireUserId(principal);
        return notificationRepository.markAllAsReadByUserId(userId);
    }

    @Override
    public long getUnreadCount(JwtPrincipal principal) {
        Long userId = SecurityUtils.requireUserId(principal);
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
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
    public NotificationResponse getNotificationResponseById(Long id, JwtPrincipal principal) {
        return notificationMapper.toResponse(getNotificationById(id, principal));
    }

    @Override
    @Transactional
    public void deleteNotification(Long id) {
        Notification notification = findNotificationById(id);
        notificationRepository.delete(notification);
    }

    @Override
    @Transactional
    public void deleteNotification(Long id, JwtPrincipal principal) {
        Notification notification = findNotificationById(id);
        SecurityUtils.assertOwnerOrAdmin(
                principal,
                notification.getUser().getId(),
                "Bạn không có quyền xóa thông báo của người khác"
        );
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

    @Override
    public PageResponse<NotificationResponse> getNotificationsPageByUserId(Long userId, int page, int size, JwtPrincipal principal) {
        SecurityUtils.assertOwnerOrAdmin(
                principal,
                userId,
                "Bạn không có quyền xem danh sách thông báo của người khác"
        );
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + userId));
        Page<NotificationResponse> result = notificationRepository.findByUser(
                user,
                PageRequest.of(PaginationUtils.sanitizePage(page), PaginationUtils.sanitizeSize(size), Sort.by("createdAt").descending())
        ).map(notificationMapper::toResponse);
        return PageResponse.from(result);
    }

    private Notification findNotificationById(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOTIFICATION_NOT_FOUND, "Notification not found with id: " + id));
    }
}
