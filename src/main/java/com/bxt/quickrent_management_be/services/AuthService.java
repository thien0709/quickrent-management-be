package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.response.LoginResponse;
import com.bxt.quickrent_management_be.dto.request.LoginRequest;

public interface AuthService {
    LoginResponse login(LoginRequest request);

    String refreshAccessToken(String authorizationHeader);
}
