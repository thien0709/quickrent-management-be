package com.bxt.quickrent_management_be.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FcmTokenRequest {

    @NotBlank(message = "FCM token không được để trống")
    @Size(max = 255, message = "FCM token không được vượt quá 255 ký tự")
    private String fcmToken;

    @Size(max = 255, message = "Thông tin thiết bị không được vượt quá 255 ký tự")
    private String deviceInfo;
}
