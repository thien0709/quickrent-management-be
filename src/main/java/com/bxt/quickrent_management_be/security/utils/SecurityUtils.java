package com.bxt.quickrent_management_be.security.utils;

import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static Long requireUserId(JwtPrincipal principal) {
        if (principal == null || principal.userId() == null) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Bạn cần đăng nhập để thực hiện thao tác này");
        }
        return principal.userId();
    }

    public static boolean isAdmin(JwtPrincipal principal) {
        if (principal != null && principal.isAdmin()) {
            return true;
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities() == null) {
            return false;
        }
        return auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    public static void assertOwnerOrAdmin(JwtPrincipal principal, Long ownerId, String message) {
        Long currentUserId = requireUserId(principal);
        if (isAdmin(principal)) {
            return;
        }
        if (ownerId == null || !currentUserId.equals(ownerId)) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, message);
        }
    }

    public static void assertParticipantOrAdmin(JwtPrincipal principal, String message, Long... participantIds) {
        Long currentUserId = requireUserId(principal);
        if (isAdmin(principal)) {
            return;
        }
        if (participantIds != null) {
            for (Long participantId : participantIds) {
                if (participantId != null && currentUserId.equals(participantId)) {
                    return;
                }
            }
        }
        throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, message);
    }
}
