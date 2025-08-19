package com.bxt.quickrent_management_be.security;

public record JwtPrincipal(Long userId, String username) {
}
