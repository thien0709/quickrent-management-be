package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.reponse.LoginResponse;
import com.bxt.quickrent_management_be.dto.reponse.RegisterResponse;
import com.bxt.quickrent_management_be.dto.reponse.UserResponse;
import com.bxt.quickrent_management_be.dto.request.LoginRequest;
import com.bxt.quickrent_management_be.dto.request.RegisterRequest;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.services.AuthService;
import com.bxt.quickrent_management_be.services.UserService;
import com.bxt.quickrent_management_be.utils.JwtUtils;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiUserController {

    @Autowired
    private UserService userService;
    @Autowired
    private AuthService authService;


    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestPart("request") RegisterRequest req, @RequestPart (value = "avatar") MultipartFile avatar) {
        RegisterResponse u = userService.addUser(req, avatar);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(u);
    }

    @PatchMapping("/users/{id}/profile")
    public ResponseEntity<?> updateProfile(
            @PathVariable Long id,
            @ModelAttribute RegisterRequest request) {

        RegisterResponse updatedUser = userService.editProfile(id, request);
        return ResponseEntity.ok(updatedUser);
    }

    @PostMapping("/users/{id}/change-password")
    public ResponseEntity<?> changePassword(
            @PathVariable Long id,
            @RequestParam String oldPassword,
            @RequestParam String newPassword) {
        try {
            boolean isChanged = userService.changePassword(id, oldPassword, newPassword);
            if (isChanged) {
                return ResponseEntity.ok(Map.of("message", "Mật khẩu đã được thay đổi thành công"));
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Thay đổi mật khẩu không thành công"));
            }
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", ex.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Đã xảy ra lỗi khi thay đổi mật khẩu"));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refresh(@RequestHeader("Authorization") String bearer) {
        try {
            String token = bearer.replace("Bearer ", "");
            if (!JwtUtils.validateRefreshToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Refresh token invalid");
            }

            String username = JwtUtils.validateTokenAndGetUsername(token);
            String newAccessToken = JwtUtils.generateAccessToken(username);

            return ResponseEntity.ok(Map.of("accessToken", newAccessToken));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Token error");
        }
    }

    @GetMapping("/users/profile")
    public ResponseEntity<?> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
        String username = userDetails.getUsername();
        UserResponse user = userService.getUserByUsername(username);
        return ResponseEntity.ok(user);
    }

    @PatchMapping("users/{id}/location")
    public ResponseEntity<?> updateLocation(
            @PathVariable Long id,
            @RequestBody Map<String, BigDecimal> location) {
        try {
            boolean updated = userService.updateLocation(id, location);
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





}
