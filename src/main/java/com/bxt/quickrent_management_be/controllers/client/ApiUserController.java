package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.request.ChangePasswordRequest;
import com.bxt.quickrent_management_be.dto.request.LoginRequest;
import com.bxt.quickrent_management_be.dto.request.RegisterRequest;
import com.bxt.quickrent_management_be.dto.response.LoginResponse;
import com.bxt.quickrent_management_be.dto.response.RegisterResponse;
import com.bxt.quickrent_management_be.dto.response.UserResponse;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.security.utils.SecurityUtils;
import com.bxt.quickrent_management_be.services.AuthService;
import com.bxt.quickrent_management_be.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiUserController {

    private final UserService userService;
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> registerUser(
            @RequestPart("request") @Valid RegisterRequest req,
            @RequestPart(value = "avatar", required = false) MultipartFile avatar) {
        req.setRole(null);
        RegisterResponse u = userService.addUser(req, avatar);
        return ResponseEntity.status(HttpStatus.CREATED).body(u);
    }

    @PatchMapping("/users/profile")
    public ResponseEntity<RegisterResponse> updateProfile(
            @RequestPart("request") RegisterRequest request,
            @RequestPart(value = "avatar", required = false) MultipartFile avatar,
            @AuthenticationPrincipal JwtPrincipal principal) {
        Long userId = SecurityUtils.requireUserId(principal);
        RegisterResponse updatedUser = userService.editProfile(userId, request, avatar);
        return ResponseEntity.ok(updatedUser);
    }

    @PostMapping("/users/{id}/change-password")
    public ResponseEntity<Map<String, String>> changePassword(
            @PathVariable Long id,
            @RequestBody @Valid ChangePasswordRequest request,
            @AuthenticationPrincipal JwtPrincipal principal) {
        SecurityUtils.assertOwnerOrAdmin(principal, id, "Bạn không có quyền đổi mật khẩu của tài khoản khác");
        boolean isChanged = userService.changePassword(id, request.getOldPassword(), request.getNewPassword());
        if (isChanged) {
            return ResponseEntity.ok(Map.of("message", "Mật khẩu đã được thay đổi thành công"));
        }
        throw new BusinessException(ErrorCode.INVALID_REQUEST, "Thay đổi mật khẩu không thành công");
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<Map<String, String>> refreshToken(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        String newAccessToken = authService.refreshAccessToken(authorizationHeader);
        return ResponseEntity.ok(Map.of("accessToken", newAccessToken));
    }

    @GetMapping("/users/profile")
    public ResponseEntity<UserResponse> getProfile(@AuthenticationPrincipal JwtPrincipal principal) {
        Long userId = SecurityUtils.requireUserId(principal);
        UserResponse user = userService.getUserById(userId);
        return ResponseEntity.ok(user);
    }

    @PatchMapping("/users/location")
    public ResponseEntity<Map<String, String>> updateLocation(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestBody Map<String, BigDecimal> location) {
        Long userId = SecurityUtils.requireUserId(principal);
        boolean updated = userService.updateLocation(userId, location);
        if (updated) {
            return ResponseEntity.ok(Map.of("message", "Cập nhật vị trí thành công"));
        }
        throw new BusinessException(ErrorCode.INVALID_REQUEST, "Cập nhật vị trí không thành công");
    }

    @GetMapping("/users/{id}/location")
    public ResponseEntity<Map<String, BigDecimal>> getUserLocation(@PathVariable Long id) {
        Map<String, BigDecimal> location = userService.getUserLocation(id);
        return ResponseEntity.ok(location);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponse> getUserNameById(@PathVariable Long id) {
        UserResponse userName = userService.getUserNameById(id);
        return ResponseEntity.ok(userName);
    }
}
