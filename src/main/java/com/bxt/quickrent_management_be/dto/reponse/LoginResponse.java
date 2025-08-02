package com.bxt.quickrent_management_be.dto.reponse;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginResponse {
    private String access_token;
    private String refresh_token;
    private String username;
    private String role;

}
