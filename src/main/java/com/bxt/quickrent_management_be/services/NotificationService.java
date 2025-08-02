package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.request.NotificationRequest;
import com.bxt.quickrent_management_be.entities.Notification;

import java.util.List;

public interface NotificationService {
    Notification createNotification(NotificationRequest notificationRequest);
    Notification updateNotificationStatus(Long id, Boolean isRead);
    Notification getNotificationById(Long id);
    void deleteNotification(Long id);
    void sendNotification(Notification notification);
    void markAsRead(Long id);
    void markAsUnread(Long id);
    List<Notification> getNotificationsByUserId(Long userId);
}
