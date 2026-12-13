package com.bxt.quickrent_management_be.configs;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;

@Slf4j
@Configuration
@ConditionalOnProperty(name = "app.firebase.enabled", havingValue = "true")
public class FirebaseAdminConfig {

    @Value("${app.firebase.sa.b64:}")           private String saB64Prop;
    @Value("${app.firebase.credentials-path:}") private String credPathProp;
    @Value("${app.firebase.default-file:quickrent-c2d31-firebase-adminsdk-fbsvc-d051ca1b17.json}")
    private String defaultFileName;

    @Bean
    public FirebaseApp firebaseApp() throws Exception {
        if (!FirebaseApp.getApps().isEmpty()) {
            return FirebaseApp.getInstance();
        }
        try (InputStream in = resolveCredentialsStream()) {
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(in))
                    .build();
            FirebaseApp app = FirebaseApp.initializeApp(options);
            log.info("[FCM] Firebase initialized successfully.");
            return app;
        }
    }

    @Bean
    public FirebaseMessaging firebaseMessaging(FirebaseApp app) {
        return FirebaseMessaging.getInstance(app);
    }

    // -------- helpers giữ nguyên ----------
    private InputStream resolveCredentialsStream() throws Exception {
        String saB64 = (saB64Prop != null && !saB64Prop.isBlank())
                ? saB64Prop
                : System.getenv("APP_FIREBASE_SA_B64");
        if (saB64 != null && !saB64.isBlank()) {
            log.info("[FCM] Using credentials from APP_FIREBASE_SA_B64/property (base64).");
            byte[] json = Base64.getDecoder().decode(saB64);
            return new ByteArrayInputStream(json);
        }

        String envPath = System.getenv("GOOGLE_APPLICATION_CREDENTIALS");
        if (envPath != null && !envPath.isBlank()) {
            Path p = normalizePath(envPath);
            log.info("[FCM] Using credentials from GOOGLE_APPLICATION_CREDENTIALS: {}", p);
            requireFile(p);
            return Files.newInputStream(p);
        }

        if (credPathProp != null && !credPathProp.isBlank()) {
            Path p = normalizePath(credPathProp);
            log.info("[FCM] Using credentials from app.firebase.credentials-path: {}", p);
            requireFile(p);
            return Files.newInputStream(p);
        }

        Path fallback = Paths.get(System.getProperty("user.dir"), "secrets", defaultFileName)
                .toAbsolutePath().normalize();
        log.warn("[FCM] Falling back to hardcoded path: {}", fallback);
        requireFile(fallback);
        return Files.newInputStream(fallback);
    }

    private Path normalizePath(String path) {
        Path p = Paths.get(path);
        return p.isAbsolute() ? p.normalize()
                : Paths.get(System.getProperty("user.dir")).resolve(p).normalize();
    }

    private void requireFile(Path p) {
        if (!Files.exists(p)) {
            throw new IllegalStateException("Firebase credentials not found at: " + p);
        }
    }
}
