package com.bxt.quickrent_management_be.dto.request;

import com.bxt.quickrent_management_be.common.validation.OnCreate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificationRequest {

    @NotNull(groups = OnCreate.class, message = "userId không được để trống")
    private Long userId;

    @NotBlank(groups = OnCreate.class, message = "Loại thông báo không được để trống")
    private String notificationType;

    @NotBlank(groups = OnCreate.class, message = "Tiêu đề thông báo không được để trống")
    @Size(max = 255, message = "Tiêu đề thông báo không được vượt quá 255 ký tự")
    private String title;

    @Size(max = 255, message = "Nội dung thông báo không được vượt quá 255 ký tự")
    private String message;

    private String referenceType;
    private Long referenceId;
}
