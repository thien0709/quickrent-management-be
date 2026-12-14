package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.common.events.NotificationPushEvent;
import com.bxt.quickrent_management_be.services.NotificationPushService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class NotificationPushEventListener {

    private final NotificationPushService notificationPushService;

    @Async("fcmTaskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleNotificationPush(NotificationPushEvent event) {
        notificationPushService.dispatchFcmPush(event);
    }
}
