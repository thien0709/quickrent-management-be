package com.bxt.quickrent_management_be.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginResponse {
    private String accessToken;
    private String refreshToken;
    private String username;
    private String role;
    private Long userId;
}
