package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.request.NotificationRequest;
import com.bxt.quickrent_management_be.dto.response.NotificationResponse;
import com.bxt.quickrent_management_be.dto.response.PageResponse;
import com.bxt.quickrent_management_be.entities.Notification;
import com.bxt.quickrent_management_be.security.JwtPrincipal;

import java.util.List;

public interface NotificationService {
    Notification createNotification(NotificationRequest notificationRequest);
    NotificationResponse createNotificationResponse(NotificationRequest notificationRequest);
    Notification updateNotificationStatus(Long id, Boolean isRead);
    Notification updateNotificationStatus(Long id, Boolean isRead, JwtPrincipal principal);
    NotificationResponse updateNotificationStatusResponse(Long id, Boolean isRead, JwtPrincipal principal);
    NotificationResponse markAsReadResponse(Long id, JwtPrincipal principal);
    int markAllAsRead(JwtPrincipal principal);
    long getUnreadCount(JwtPrincipal principal);
    Notification getNotificationById(Long id);
    Notification getNotificationById(Long id, JwtPrincipal principal);
    NotificationResponse getNotificationResponseById(Long id, JwtPrincipal principal);
    void deleteNotification(Long id);
    void deleteNotification(Long id, JwtPrincipal principal);
    void sendNotification(Notification notification);
    void markAsRead(Long id);
    void markAsUnread(Long id);
    List<Notification> getNotificationsByUserId(Long userId);
    List<Notification> getNotificationsByUserId(Long userId, JwtPrincipal principal);
    PageResponse<NotificationResponse> getNotificationsPageByUserId(Long userId, int page, int size, JwtPrincipal principal);
}
