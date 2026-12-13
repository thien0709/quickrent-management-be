package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.response.LoginResponse;
import com.bxt.quickrent_management_be.dto.response.RegisterResponse;
import com.bxt.quickrent_management_be.dto.response.UserResponse;
import com.bxt.quickrent_management_be.dto.request.LoginRequest;
import com.bxt.quickrent_management_be.dto.request.RegisterRequest;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.AuthService;
import com.bxt.quickrent_management_be.services.UserService;
import com.bxt.quickrent_management_be.security.utils.JwtUtils;
import com.nimbusds.jwt.JWTClaimsSet;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiUserController {

    @Autowired
    private UserService userService;
    @Autowired
    private AuthService authService;


    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestPart("request") @Valid RegisterRequest req, @RequestPart(value = "avatar", required = false) MultipartFile avatar) {
        req.setRole(null);
        RegisterResponse u = userService.addUser(req, avatar);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(u);
    }

    @PatchMapping("/users/profile")
    public ResponseEntity<?> updateProfile(
            @RequestPart("request") RegisterRequest request,
            @RequestPart(value = "avatar", required = false) MultipartFile avatar,
            @AuthenticationPrincipal JwtPrincipal principal) {
        Long userId = principal.userId();
        RegisterResponse updatedUser = userService.editProfile(userId, request, avatar);
        return ResponseEntity.ok(updatedUser);
    }

    @PostMapping("/users/{id}/change-password")
    public ResponseEntity<?> changePassword(
            @PathVariable Long id,
            @RequestParam String oldPassword,
            @RequestParam String newPassword,
            @AuthenticationPrincipal JwtPrincipal principal) {
        if (principal == null || !principal.userId().equals(id)) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Bạn không có quyền đổi mật khẩu của tài khoản khác");
        }
        boolean isChanged = userService.changePassword(id, oldPassword, newPassword);
        if (isChanged) {
            return ResponseEntity.ok(Map.of("message", "Mật khẩu đã được thay đổi thành công"));
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Thay đổi mật khẩu không thành công"));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(@RequestHeader("Authorization") String authorizationHeader) {
        // 1. Kiểm tra header có đúng định dạng "Bearer <token>" không
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid Authorization header.");
        }

        try {
            String refreshToken = authorizationHeader.substring(7);
            JWTClaimsSet claims = JwtUtils.getClaimsFromToken(refreshToken);
            if (claims == null || !JwtUtils.TOKEN_TYPE_REFRESH.equals(claims.getStringClaim("type"))) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Refresh token is invalid or expired.");
            }
            String username = claims.getSubject();
            Long userId = claims.getLongClaim("userId");
            String role = claims.getStringClaim("role");
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token: Missing userId claim.");
            }
            String newAccessToken = JwtUtils.generateAccessToken(username, userId, role);

            return ResponseEntity.ok(Map.of("accessToken", newAccessToken));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while processing the token.");
        }
    }

    @GetMapping("/users/profile")
    public ResponseEntity<?> getProfile(@AuthenticationPrincipal JwtPrincipal principal) {
        Long userId = principal.userId();
        UserResponse user = userService.getUserById(userId);
        return ResponseEntity.ok(user);
    }

    @PatchMapping("users/location")
    public ResponseEntity<?> updateLocation(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestBody Map<String, BigDecimal> location) {
        try {
            boolean updated = userService.updateLocation(principal.userId(), location);
            if (updated) {
                return ResponseEntity.ok(Map.of("message", "Cập nhật vị trí thành công"));
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Cập nhật vị trí không thành công"));
            }
        } catch (BusinessException e) {
            return ResponseEntity.status(e.getErrorCode().getStatus()).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Đã xảy ra lỗi khi cập nhật vị trí"));
        }
    }

    @GetMapping("/users/{id}/location")
    public ResponseEntity<?> getUserLocation(@PathVariable Long id) {
        Map<String, BigDecimal> location = userService.getUserLocation(id);
        return ResponseEntity.ok(location);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUserNameById(@PathVariable Long id) {
        UserResponse userName = userService.getUserNameById(id);
        return ResponseEntity.ok(userName);
    }





}
