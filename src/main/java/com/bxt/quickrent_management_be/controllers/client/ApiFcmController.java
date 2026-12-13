package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.entities.UserFcmToken;
import com.bxt.quickrent_management_be.repositories.UserFcmTokenRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/fcm")
@RequiredArgsConstructor
public class ApiFcmController {

    private final UserFcmTokenRepository tokenRepo;
    private final UserRepository userRepo;

    public record RegisterTokenReq(String fcmToken, String deviceInfo) {
    }

    @PostMapping("/register")
    @Transactional
    public ResponseEntity<Void> register(
            @RequestBody RegisterTokenReq req,
            @AuthenticationPrincipal JwtPrincipal principal) {
        if (principal == null) return ResponseEntity.status(401).build();
        if (req.fcmToken() == null || req.fcmToken().isBlank()) return ResponseEntity.badRequest().build();

        User user = userRepo.getReferenceById(principal.userId());
        tokenRepo.findByUserAndFcmToken(user, req.fcmToken()).orElseGet(() -> {
            var t = new UserFcmToken();
            t.setUser(user);
            t.setFcmToken(req.fcmToken());
            t.setDeviceInfo(req.deviceInfo());
            t.setCreatedAt(Instant.now());
            return tokenRepo.save(t);
        });
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/register")
    @Transactional
    public ResponseEntity<Void> unregister(
            @RequestParam("token") String token,
            @AuthenticationPrincipal JwtPrincipal principal) {
        if (principal == null) return ResponseEntity.status(401).build();
        User user = userRepo.getReferenceById(principal.userId());
        tokenRepo.findByUserAndFcmToken(user, token).ifPresent(tokenRepo::delete);
        return ResponseEntity.noContent().build();
    }

}
