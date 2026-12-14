package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.common.events.NotificationPushEvent;
import com.bxt.quickrent_management_be.dto.enums.NotificationReferenceType;
import com.bxt.quickrent_management_be.dto.enums.NotificationType;

import java.util.List;

public interface NotificationPushService {

    void notifyUser(Long userId,
                    NotificationType type,
                    String title,
                    String body,
                    NotificationReferenceType referenceType,
                    Long referenceId);

    void notifyUser(Long userId,
                    NotificationType type,
                    String title,
                    String body,
                    String referenceType,
                    Long referenceId);

    void notifyUsers(List<Long> userIds,
                     NotificationType type,
                     String title,
                     String body,
                     String referenceType,
                     Long referenceId);

    void dispatchFcmPush(NotificationPushEvent event);
}
