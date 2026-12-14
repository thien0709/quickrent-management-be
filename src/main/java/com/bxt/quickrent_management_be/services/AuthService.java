package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.request.LoginRequest;
import com.bxt.quickrent_management_be.dto.request.LogoutRequest;
import com.bxt.quickrent_management_be.dto.response.LoginResponse;
import com.bxt.quickrent_management_be.security.JwtPrincipal;

public interface AuthService {
    LoginResponse login(LoginRequest request);

    String refreshAccessToken(String authorizationHeader);

    void logout(LogoutRequest request, JwtPrincipal principal);
}
