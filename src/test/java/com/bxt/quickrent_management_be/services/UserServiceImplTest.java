package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.enums.Role;
import com.bxt.quickrent_management_be.dto.response.UserResponse;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.UserMapper;
import com.bxt.quickrent_management_be.repositories.RefreshTokenRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock private UserRepository userRepo;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private CloudinaryService cloudinaryService;
    @Mock private BCryptPasswordEncoder passwordEncoder;
    @Mock private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void deleteUser_shouldSoftDeleteAndRevokeRefreshTokens() {
        User user = new User();
        user.setId(5L);
        user.setIsActive(true);

        when(userRepo.findByIdAndDeletedAtIsNull(5L)).thenReturn(Optional.of(user));
        when(userRepo.save(user)).thenReturn(user);

        boolean deleted = userService.deleteUser(5L);

        assertThat(deleted).isTrue();
        assertThat(user.getIsActive()).isFalse();
        assertThat(user.getDeletedAt()).isNotNull();
        verify(userRepo).save(user);
        verify(userRepo, never()).deleteById(5L);
        verify(refreshTokenRepository).revokeAllActiveByUserId(eq(5L), any(Instant.class));
    }

    @Test
    void changePasswordAndBlockUser_shouldRevokeAllRefreshTokens() {
        User user = new User();
        user.setId(6L);
        user.setPassword("encodedOld");
        user.setIsActive(true);

        when(userRepo.findByIdAndDeletedAtIsNull(6L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPass", "encodedOld")).thenReturn(true);
        when(passwordEncoder.encode("newPass123")).thenReturn("encodedNew");

        assertThat(userService.changePassword(6L, "oldPass", "newPass123")).isTrue();
        assertThat(userService.blockUser(6L)).isTrue();
        assertThat(user.getIsActive()).isFalse();
        verify(refreshTokenRepository, org.mockito.Mockito.times(2))
                .revokeAllActiveByUserId(eq(6L), any(Instant.class));
    }

    @Test
    void getUserById_shouldThrowUserNotFound_whenUserSoftDeleted() {
        when(userRepo.findByIdAndDeletedAtIsNull(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserById(5L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.USER_NOT_FOUND);
    }

    @Test
    void getUsers_shouldExcludeSoftDeletedUsers() {
        User activeUser = new User();
        activeUser.setId(1L);
        activeUser.setRole(Role.USER);

        UserResponse dto = new UserResponse();
        dto.setId(1L);

        when(userRepo.findAllByDeletedAtIsNull()).thenReturn(List.of(activeUser));
        when(userMapper.toResponseList(List.of(activeUser))).thenReturn(List.of(dto));

        List<UserResponse> result = userService.getUsers(Map.of());

        assertThat(result).hasSize(1);
        verify(userRepo).findAllByDeletedAtIsNull();
    }
}
