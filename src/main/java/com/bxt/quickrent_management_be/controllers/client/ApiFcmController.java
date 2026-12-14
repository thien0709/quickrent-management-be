package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.common.dto.ApiResponse;
import com.bxt.quickrent_management_be.dto.request.FcmTokenRequest;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.security.utils.SecurityUtils;
import com.bxt.quickrent_management_be.services.FcmTokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fcm")
@RequiredArgsConstructor
public class ApiFcmController {

    private final FcmTokenService fcmTokenService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(
            @RequestBody @Valid FcmTokenRequest req,
            @AuthenticationPrincipal JwtPrincipal principal) {
        Long userId = SecurityUtils.requireUserId(principal);
        fcmTokenService.registerToken(userId, req.getFcmToken(), req.getDeviceInfo());
        return ResponseEntity.ok(ApiResponse.ok("Đăng ký FCM token thành công", null));
    }

    @DeleteMapping("/register")
    public ResponseEntity<ApiResponse<Void>> unregister(
            @RequestParam("token") String token,
            @AuthenticationPrincipal JwtPrincipal principal) {
        Long userId = SecurityUtils.requireUserId(principal);
        fcmTokenService.unregisterToken(userId, token);
        return ResponseEntity.ok(ApiResponse.ok("Hủy đăng ký FCM token thành công", null));
    }
}
