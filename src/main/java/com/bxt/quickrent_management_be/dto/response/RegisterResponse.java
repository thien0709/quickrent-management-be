package com.bxt.quickrent_management_be.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class RegisterResponse {
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private String phoneNumber;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String avatarUrl;
    private String role;
    private String createdAt;
    private Boolean isActive;

}
