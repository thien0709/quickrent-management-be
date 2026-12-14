package com.bxt.quickrent_management_be.security;

public record JwtPrincipal(Long userId, String username, String role) {
    public JwtPrincipal(Long userId, String username) {
        this(userId, username, "USER");
    }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role) || "ROLE_ADMIN".equalsIgnoreCase(role);
    }
}
