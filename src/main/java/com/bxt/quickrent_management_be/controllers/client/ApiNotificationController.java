package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.request.NotificationRequest;
import com.bxt.quickrent_management_be.entities.Notification;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiNotificationController {

    private final NotificationService notificationService;

    @PostMapping("/notifications")
    @PreAuthorize("hasRole('ADMIN')")
    public Notification createNotification(@ModelAttribute NotificationRequest notificationRequest) {
        return notificationService.createNotification(notificationRequest);
    }

    @GetMapping("/notifications/{id}")
    public Notification getNotificationById(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        return notificationService.getNotificationById(id, principal);
    }

    @PutMapping("/notifications/{id}")
    public Notification updateNotificationStatus(
            @PathVariable Long id,
            @RequestParam Boolean isRead,
            @AuthenticationPrincipal JwtPrincipal principal) {
        return notificationService.updateNotificationStatus(id, isRead, principal);
    }

    @GetMapping("/notifications/user/{userId}")
    public List<Notification> getNotificationsByUserId(
            @PathVariable Long userId,
            @AuthenticationPrincipal JwtPrincipal principal) {
        return notificationService.getNotificationsByUserId(userId, principal);
    }
}
