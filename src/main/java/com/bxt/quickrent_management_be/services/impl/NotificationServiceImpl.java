package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.request.NotificationRequest;
import com.bxt.quickrent_management_be.entities.Notification;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.ItemMapper;
import com.bxt.quickrent_management_be.mappers.NotificationMapper;
import com.bxt.quickrent_management_be.repositories.NotificationRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationMapper notificationMapper;
    @Autowired
    private NotificationRepository notificationRepository;
    @Autowired
    private UserRepository userRepository;

    @Override
    public Notification createNotification(NotificationRequest notificationRequest) {
        User user = userRepository.findById(notificationRequest.getUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + notificationRequest.getUserId()));
        Notification notification = notificationMapper.toEntity(notificationRequest);
        notification.setUser(user);
        notification.setCreatedAt(Instant.now());
        notification.setIsRead(Boolean.FALSE);
        return notificationRepository.save(notification);
    }

    @Override
    public Notification updateNotificationStatus(Long id, Boolean isRead) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found with id: " + id));
        notification.setIsRead(isRead);
        return notificationRepository.save(notification);
    }


    @Override
    public Notification getNotificationById(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Notification not found with id: " + id));
    }

    @Override
    public void deleteNotification(Long id) {

    }

    @Override
    public void sendNotification(Notification notification) {

    }

    @Override
    public void markAsRead(Long id) {

    }

    @Override
    public void markAsUnread(Long id) {

    }

    @Override
    public List<Notification> getNotificationsByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        return notificationRepository.findByUser(user);
    }
}
