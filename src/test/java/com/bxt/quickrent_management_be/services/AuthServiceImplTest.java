package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.enums.Role;
import com.bxt.quickrent_management_be.dto.request.LoginRequest;
import com.bxt.quickrent_management_be.dto.request.LogoutRequest;
import com.bxt.quickrent_management_be.dto.response.LoginResponse;
import com.bxt.quickrent_management_be.entities.RefreshToken;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.UserMapper;
import com.bxt.quickrent_management_be.repositories.RefreshTokenRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.security.utils.JwtUtils;
import com.bxt.quickrent_management_be.services.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private UserMapper userMapper;

    @InjectMocks
    private AuthServiceImpl authService;

    @BeforeAll
    static void initJwtSecret() {
        new JwtUtils().setSecret("0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef");
    }

    @Test
    void login_shouldPersistHashedRefreshToken() {
        LoginRequest req = new LoginRequest();
        req.setUsername("alice");
        req.setPassword("secret");

        User user = new User();
        user.setId(10L);
        user.setUsername("alice");
        user.setPassword("encoded");
        user.setIsActive(true);
        user.setRole(Role.USER);

        when(userRepository.findByUsernameAndDeletedAtIsNull("alice")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret", "encoded")).thenReturn(true);
        when(userMapper.toLoginResponse(user)).thenReturn(new LoginResponse());

        LoginResponse response = authService.login(req);

        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(captor.capture());
        assertThat(captor.getValue().getTokenHash()).isEqualTo(JwtUtils.hashToken(response.getRefreshToken()));
        assertThat(captor.getValue().getRevoked()).isFalse();
        assertThat(captor.getValue().getUser()).isSameAs(user);
    }

    @Test
    void login_shouldFail_whenUserIsSoftDeleted() {
        LoginRequest req = new LoginRequest();
        req.setUsername("deleted_user");
        req.setPassword("secret");

        when(userRepository.findByUsernameAndDeletedAtIsNull("deleted_user")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(req))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_CREDENTIALS);
    }

    @Test
    void login_shouldThrowAccountBlocked_whenUserInactive() {
        LoginRequest req = new LoginRequest();
        req.setUsername("blocked_user");
        req.setPassword("secret");

        User user = new User();
        user.setUsername("blocked_user");
        user.setPassword("encoded");
        user.setIsActive(false);

        when(userRepository.findByUsernameAndDeletedAtIsNull("blocked_user")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret", "encoded")).thenReturn(true);

        assertThatThrownBy(() -> authService.login(req))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.ACCOUNT_BLOCKED);
    }

    @Test
    void refreshAccessToken_shouldFail_whenTokenIsRevoked() throws Exception {
        String refreshToken = JwtUtils.generateRefreshToken("alice", 10L, "USER");
        User user = new User();
        user.setId(10L);
        RefreshToken revoked = new RefreshToken();
        revoked.setUser(user);
        revoked.setTokenHash(JwtUtils.hashToken(refreshToken));
        revoked.setRevoked(true);
        revoked.setExpiresAt(Instant.now().plus(1, ChronoUnit.DAYS));

        when(refreshTokenRepository.findByTokenHash(JwtUtils.hashToken(refreshToken)))
                .thenReturn(Optional.of(revoked));

        assertThatThrownBy(() -> authService.refreshAccessToken("Bearer " + refreshToken))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.TOKEN_VALIDATION_ERROR);
    }

    @Test
    void refreshAccessToken_shouldFail_whenUserIsSoftDeleted() throws Exception {
        String refreshToken = JwtUtils.generateRefreshToken("deleted_user", 55L, "USER");
        User user = new User();
        user.setId(55L);
        RefreshToken stored = activeStoredToken(user, refreshToken);

        when(refreshTokenRepository.findByTokenHash(JwtUtils.hashToken(refreshToken))).thenReturn(Optional.of(stored));
        when(userRepository.findByIdAndDeletedAtIsNull(55L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.refreshAccessToken("Bearer " + refreshToken))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.TOKEN_VALIDATION_ERROR);
    }

    @Test
    void refreshAccessToken_shouldThrowAccountBlocked_whenUserInactive() throws Exception {
        String refreshToken = JwtUtils.generateRefreshToken("blocked_user", 56L, "USER");
        User blocked = new User();
        blocked.setId(56L);
        blocked.setUsername("blocked_user");
        blocked.setIsActive(false);
        blocked.setRole(Role.USER);

        when(refreshTokenRepository.findByTokenHash(JwtUtils.hashToken(refreshToken)))
                .thenReturn(Optional.of(activeStoredToken(blocked, refreshToken)));
        when(userRepository.findByIdAndDeletedAtIsNull(56L)).thenReturn(Optional.of(blocked));

        assertThatThrownBy(() -> authService.refreshAccessToken("Bearer " + refreshToken))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.ACCOUNT_BLOCKED);
    }

    @Test
    void refreshAccessToken_shouldRejectAccessTokenAndReturnNewAccessTokenForActiveUser() throws Exception {
        String accessToken = JwtUtils.generateAccessToken("active_user", 57L, "USER");
        assertThatThrownBy(() -> authService.refreshAccessToken("Bearer " + accessToken))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.TOKEN_VALIDATION_ERROR);

        String refreshToken = JwtUtils.generateRefreshToken("active_user", 57L, "USER");
        User active = new User();
        active.setId(57L);
        active.setUsername("active_user");
        active.setIsActive(true);
        active.setRole(Role.USER);

        when(refreshTokenRepository.findByTokenHash(JwtUtils.hashToken(refreshToken)))
                .thenReturn(Optional.of(activeStoredToken(active, refreshToken)));
        when(userRepository.findByIdAndDeletedAtIsNull(57L)).thenReturn(Optional.of(active));

        String newAccessToken = authService.refreshAccessToken("Bearer " + refreshToken);
        assertThat(newAccessToken).isNotBlank();
        assertThat(JwtUtils.getClaimsFromToken(newAccessToken).getStringClaim("type"))
                .isEqualTo(JwtUtils.TOKEN_TYPE_ACCESS);
    }

    @Test
    void logout_shouldRevokeSpecificTokenAndDenyOtherUsers() throws Exception {
        String rawRefresh = JwtUtils.generateRefreshToken("alice", 10L, "USER");
        User owner = new User();
        owner.setId(10L);
        RefreshToken stored = activeStoredToken(owner, rawRefresh);

        when(refreshTokenRepository.findByTokenHash(JwtUtils.hashToken(rawRefresh))).thenReturn(Optional.of(stored));

        LogoutRequest req = new LogoutRequest();
        req.setRefreshToken(rawRefresh);

        // User 20 cannot revoke user 10's refresh token
        assertThatThrownBy(() -> authService.logout(req, new JwtPrincipal(20L, "bob", "USER")))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);

        // User 10 revokes own token
        authService.logout(req, new JwtPrincipal(10L, "alice", "USER"));
        assertThat(stored.getRevoked()).isTrue();
        assertThat(stored.getRevokedAt()).isNotNull();
        verify(refreshTokenRepository).save(stored);

        // Empty body revokes all active tokens of caller
        authService.logout(null, new JwtPrincipal(10L, "alice", "USER"));
        verify(refreshTokenRepository).revokeAllActiveByUserId(eq(10L), any(Instant.class));
    }

    private RefreshToken activeStoredToken(User user, String rawToken) {
        RefreshToken rt = new RefreshToken();
        rt.setUser(user);
        rt.setTokenHash(JwtUtils.hashToken(rawToken));
        rt.setRevoked(false);
        rt.setExpiresAt(Instant.now().plus(7, ChronoUnit.DAYS));
        return rt;
    }
}
