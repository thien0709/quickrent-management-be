package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.request.NotificationRequest;
import com.bxt.quickrent_management_be.entities.Notification;
import com.bxt.quickrent_management_be.services.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ApiNotificationController {

    @Autowired
    private NotificationService notificationService;

    @PostMapping("/notifications")
    public Notification createNotification(@ModelAttribute NotificationRequest notificationRequest) {
        return notificationService.createNotification(notificationRequest);
    }

    @GetMapping("/notifications/{id}")
    public Notification getNotificationById(@PathVariable Long id) {
        return notificationService.getNotificationById(id);
    }

    @PutMapping("/notifications/{id}")
    public Notification updateNotificationStatus(@PathVariable Long id,@RequestParam Boolean isRead) {
        return notificationService.updateNotificationStatus(id, isRead);
    }

    @GetMapping("/notifications/user/{userId}")
    public List<Notification> getNotificationsByUserId(@PathVariable Long userId) {
        return notificationService.getNotificationsByUserId(userId);
    }
}
