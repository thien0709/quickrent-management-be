package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.response.NotificationResponse;
import com.bxt.quickrent_management_be.entities.Notification;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.NotificationMapper;
import com.bxt.quickrent_management_be.repositories.NotificationRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.impl.NotificationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock private NotificationMapper notificationMapper;
    @Mock private NotificationRepository notificationRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    @Test
    void updateNotificationStatus_shouldThrowNotificationNotFound_whenMissing() {
        when(notificationRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> notificationService.updateNotificationStatus(404L, true))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOTIFICATION_NOT_FOUND);
    }

    @Test
    void getNotificationsByUserId_shouldThrowUserNotFound_whenUserMissing() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> notificationService.getNotificationsByUserId(999L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.USER_NOT_FOUND);
    }

    @Test
    void markAsReadAndUnread_shouldUpdateFlag() {
        Notification notification = new Notification();
        notification.setId(1L);
        notification.setIsRead(false);

        when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification));
        when(notificationRepository.save(notification)).thenReturn(notification);

        notificationService.markAsRead(1L);
        assertThat(notification.getIsRead()).isTrue();

        notificationService.markAsUnread(1L);
        assertThat(notification.getIsRead()).isFalse();
    }

    @Test
    void deleteNotification_shouldDeleteExistingNotification() {
        Notification notification = new Notification();
        notification.setId(2L);
        when(notificationRepository.findById(2L)).thenReturn(Optional.of(notification));

        notificationService.deleteNotification(2L);

        verify(notificationRepository).delete(notification);
    }

    @Test
    void principalScopedNotificationEndpoints_shouldEnforceOwnershipAndBulkRead() {
        User owner = new User();
        owner.setId(10L);
        Notification n = new Notification();
        n.setId(5L);
        n.setUser(owner);
        n.setIsRead(false);

        JwtPrincipal ownerPrincipal = new JwtPrincipal(10L, "alice", "USER");
        JwtPrincipal outsiderPrincipal = new JwtPrincipal(20L, "bob", "USER");

        when(notificationRepository.findById(5L)).thenReturn(Optional.of(n));
        when(notificationRepository.save(n)).thenReturn(n);
        NotificationResponse dto = new NotificationResponse();
        dto.setId(5L);
        dto.setIsRead(true);
        when(notificationMapper.toResponse(n)).thenReturn(dto);

        assertThatThrownBy(() -> notificationService.markAsReadResponse(5L, outsiderPrincipal))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);

        assertThatThrownBy(() -> notificationService.deleteNotification(5L, outsiderPrincipal))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);

        NotificationResponse readResp = notificationService.markAsReadResponse(5L, ownerPrincipal);
        assertThat(readResp.getIsRead()).isTrue();

        when(notificationRepository.markAllAsReadByUserId(10L)).thenReturn(4);
        assertThat(notificationService.markAllAsRead(ownerPrincipal)).isEqualTo(4);

        when(notificationRepository.countByUserIdAndIsReadFalse(10L)).thenReturn(3L);
        assertThat(notificationService.getUnreadCount(ownerPrincipal)).isEqualTo(3L);

        notificationService.deleteNotification(5L, ownerPrincipal);
        verify(notificationRepository).delete(n);
    }
}
