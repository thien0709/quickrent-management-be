package com.bxt.quickrent_management_be.common.events;

import com.bxt.quickrent_management_be.dto.enums.NotificationType;

public record NotificationPushEvent(
        Long userId,
        NotificationType type,
        String title,
        String body,
        String referenceType,
        Long referenceId
) {
}
