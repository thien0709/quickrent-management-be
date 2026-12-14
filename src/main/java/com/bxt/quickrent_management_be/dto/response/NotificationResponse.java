package com.bxt.quickrent_management_be.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class NotificationResponse {
    private Long id;
    private Long userId;
    private String notificationType;
    private String title;
    private String message;
    private String referenceType;
    private Long referenceId;
    private Boolean isRead;
    private Instant createdAt;
}
