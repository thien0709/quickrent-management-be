package com.bxt.quickrent_management_be.security.utils;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.util.Date;

public class JwtUtils {
    private static final String SECRET = "12345678901234567890123456789012"; // 32 ký tự
    private static final long ACCESS_TOKEN_EXPIRATION_MS = 15 * 60 * 1000; // 15 phút
    private static final long REFRESH_TOKEN_EXPIRATION_MS = 7 * 24 * 60 * 60 * 1000; // 7 ngày

    // Sửa đổi phương thức generate để nhận thêm userId
    public static String generateAccessToken(String username, Long userId) throws Exception {
        return generateToken(username, userId, ACCESS_TOKEN_EXPIRATION_MS);
    }

    public static String generateRefreshToken(String username, Long userId) throws Exception {
        return generateToken(username, userId, REFRESH_TOKEN_EXPIRATION_MS);
    }

    // Thêm userId vào claims của token
    private static String generateToken(String username, Long userId, long expirationMillis) throws Exception {
        JWSSigner signer = new MACSigner(SECRET);

        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .subject(username)
                .claim("userId", userId)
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

    // Tạo một phương thức mới để lấy claims từ token
    public static JWTClaimsSet getClaimsFromToken(String token) throws Exception {
        SignedJWT signedJWT = SignedJWT.parse(token);
        JWSVerifier verifier = new MACVerifier(SECRET);

        if (signedJWT.verify(verifier)) {
            Date expiration = signedJWT.getJWTClaimsSet().getExpirationTime();
            if (expiration.after(new Date())) {
                return signedJWT.getJWTClaimsSet();
            }
        }
        return null; // Token không hợp lệ hoặc hết hạn
    }



    // Giữ lại phương thức cũ để tương thích hoặc sửa lại cho gọn
    public static String validateTokenAndGetUsername(String token) throws Exception {
        JWTClaimsSet claims = getClaimsFromToken(token);
        return claims != null ? claims.getSubject() : null;
    }


    public static boolean validateRefreshToken(String token) throws Exception {
        JWTClaimsSet claims = getClaimsFromToken(token);
        return claims != null;
    }
}