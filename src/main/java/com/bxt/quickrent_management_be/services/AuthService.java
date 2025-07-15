package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.reponse.LoginResponse;
import com.bxt.quickrent_management_be.dto.request.LoginRequest;

public interface AuthService {
    LoginResponse login(LoginRequest request) throws Exception;
}
