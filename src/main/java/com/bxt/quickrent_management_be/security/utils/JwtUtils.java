package com.bxt.quickrent_management_be.security.utils;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Date;
import java.util.HexFormat;

@Component
public class JwtUtils {
    public static final String TOKEN_TYPE_ACCESS = "ACCESS";
    public static final String TOKEN_TYPE_REFRESH = "REFRESH";

    private static String secret = "change-me-in-env-min-32-characters-long!";
    private static final long ACCESS_TOKEN_EXPIRATION_MS = 60 * 60 * 1000L; // 60 minutes
    private static final long REFRESH_TOKEN_EXPIRATION_MS = 7 * 24 * 60 * 60 * 1000L; // 7 days

    @Value("${app.jwt.secret}")
    public void setSecret(String jwtSecret) {
        if (jwtSecret == null || jwtSecret.length() < 32) {
            throw new IllegalStateException("app.jwt.secret must be at least 32 characters long");
        }
        JwtUtils.secret = jwtSecret;
    }

    public static String generateAccessToken(String username, Long userId, String role) throws Exception {
        return generateToken(username, userId, role, TOKEN_TYPE_ACCESS, ACCESS_TOKEN_EXPIRATION_MS);
    }

    public static String generateRefreshToken(String username, Long userId, String role) throws Exception {
        return generateToken(username, userId, role, TOKEN_TYPE_REFRESH, REFRESH_TOKEN_EXPIRATION_MS);
    }

    private static String generateToken(String username, Long userId, String role, String tokenType, long expirationMillis) throws Exception {
        JWSSigner signer = new MACSigner(secret);

        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .subject(username)
                .claim("userId", userId)
                .claim("role", role != null ? role : "USER")
                .claim("type", tokenType)
                .expirationTime(new Date(System.currentTimeMillis() + expirationMillis))
                .issueTime(new Date())
                .build();

        SignedJWT signedJWT = new SignedJWT(
                new JWSHeader(JWSAlgorithm.HS256),
                claimsSet
        );

        signedJWT.sign(signer);

        return signedJWT.serialize();
    }

    public static JWTClaimsSet getClaimsFromToken(String token) throws Exception {
        SignedJWT signedJWT = SignedJWT.parse(token);
        JWSVerifier verifier = new MACVerifier(secret);

        if (signedJWT.verify(verifier)) {
            Date expiration = signedJWT.getJWTClaimsSet().getExpirationTime();
            if (expiration != null && expiration.after(new Date())) {
                return signedJWT.getJWTClaimsSet();
            }
        }
        return null;
    }

    public static String validateTokenAndGetUsername(String token) throws Exception {
        JWTClaimsSet claims = getClaimsFromToken(token);
        return claims != null ? claims.getSubject() : null;
    }

    public static boolean validateRefreshToken(String token) throws Exception {
        JWTClaimsSet claims = getClaimsFromToken(token);
        return claims != null && TOKEN_TYPE_REFRESH.equals(claims.getStringClaim("type"));
    }

    public static String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to hash token", e);
        }
    }
}