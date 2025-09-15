package com.bxt.quickrent_management_be.controllers.client;


import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.entities.UserFcmToken;
import com.bxt.quickrent_management_be.repositories.UserFcmTokenRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository; // giả sử bạn có
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/fcm")
@RequiredArgsConstructor
public class ApiFcmController {

    private final UserFcmTokenRepository tokenRepo;
    private final UserRepository userRepo; // nếu bạn không có, dùng getReference qua EntityManager

    public record RegisterTokenReq(String fcmToken, String deviceInfo, Long userId /* test-only */) {}

    @PostMapping("/register")
    @Transactional
    public ResponseEntity<Void> register(@RequestBody RegisterTokenReq req) {
        if (req.fcmToken() == null || req.fcmToken().isBlank()) return ResponseEntity.badRequest().build();

        Long uid = (req.userId() != null) ? req.userId() : 1L;
        User user = userRepo.getReferenceById(uid);

        tokenRepo.findByUserAndFcmToken(user, req.fcmToken())
                .orElseGet(() -> {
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
    public ResponseEntity<Void> unregister(@RequestParam("token") String token) {
        tokenRepo.deleteByFcmToken(token);
        return ResponseEntity.noContent().build();
    }
}
