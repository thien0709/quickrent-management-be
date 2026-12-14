package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.common.dto.ApiResponse;
import com.bxt.quickrent_management_be.common.utils.PaginationUtils;
import com.bxt.quickrent_management_be.common.validation.OnCreate;
import com.bxt.quickrent_management_be.dto.request.NotificationRequest;
import com.bxt.quickrent_management_be.dto.response.NotificationResponse;
import com.bxt.quickrent_management_be.dto.response.PageResponse;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class ApiNotificationController {

    private final NotificationService notificationService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<NotificationResponse>> createNotification(
            @ModelAttribute @Validated(OnCreate.class) NotificationRequest notificationRequest) {
        NotificationResponse created = notificationService.createNotificationResponse(notificationRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Tạo thông báo thành công", created));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getUnreadCount(
            @AuthenticationPrincipal JwtPrincipal principal) {
        long count = notificationService.getUnreadCount(principal);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("unreadCount", count)));
    }

    @PatchMapping("/read-all")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> markAllAsRead(
            @AuthenticationPrincipal JwtPrincipal principal) {
        int updatedCount = notificationService.markAllAsRead(principal);
        return ResponseEntity.ok(ApiResponse.ok("Đã đánh dấu tất cả thông báo là đã đọc", Map.of("updatedCount", updatedCount)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<NotificationResponse>> getNotificationById(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        NotificationResponse response = notificationService.getNotificationResponseById(id, principal);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<NotificationResponse>> updateNotificationStatus(
            @PathVariable Long id,
            @RequestParam Boolean isRead,
            @AuthenticationPrincipal JwtPrincipal principal) {
        NotificationResponse updated = notificationService.updateNotificationStatusResponse(id, isRead, principal);
        return ResponseEntity.ok(ApiResponse.ok("Cập nhật trạng thái thông báo thành công", updated));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<ApiResponse<NotificationResponse>> markNotificationAsRead(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        NotificationResponse updated = notificationService.markAsReadResponse(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Đã đánh dấu thông báo là đã đọc", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteNotification(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        notificationService.deleteNotification(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Xóa thông báo thành công", null));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<PageResponse<NotificationResponse>>> getNotificationsByUserId(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal JwtPrincipal principal) {
        PageResponse<NotificationResponse> result = notificationService.getNotificationsPageByUserId(
                userId,
                PaginationUtils.sanitizePage(page),
                PaginationUtils.sanitizeSize(size),
                principal
        );
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}
