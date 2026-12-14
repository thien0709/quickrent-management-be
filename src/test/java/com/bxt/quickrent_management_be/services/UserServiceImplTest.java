package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.enums.Role;
import com.bxt.quickrent_management_be.dto.response.UserResponse;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.UserMapper;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock private UserRepository userRepo;
    @Mock private CloudinaryService cloudinaryService;
    @Mock private BCryptPasswordEncoder passwordEncoder;
    @Mock private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void deleteUser_shouldSoftDeleteInsteadOfPhysicalDelete() {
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
