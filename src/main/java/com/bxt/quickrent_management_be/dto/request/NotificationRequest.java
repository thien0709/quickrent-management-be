package com.bxt.quickrent_management_be.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificationRequest {
    private Long userId;
    private String notificationType;
    private String title;
    private String message;
    private String referenceType;
    private Long referenceId;

}
