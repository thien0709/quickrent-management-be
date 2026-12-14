package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.request.NotificationRequest;
import com.bxt.quickrent_management_be.entities.Notification;
import com.bxt.quickrent_management_be.security.JwtPrincipal;

import java.util.List;

public interface NotificationService {
    Notification createNotification(NotificationRequest notificationRequest);
    Notification updateNotificationStatus(Long id, Boolean isRead);
    Notification updateNotificationStatus(Long id, Boolean isRead, JwtPrincipal principal);
    Notification getNotificationById(Long id);
    Notification getNotificationById(Long id, JwtPrincipal principal);
    void deleteNotification(Long id);
    void sendNotification(Notification notification);
    void markAsRead(Long id);
    void markAsUnread(Long id);
    List<Notification> getNotificationsByUserId(Long userId);
    List<Notification> getNotificationsByUserId(Long userId, JwtPrincipal principal);
}
