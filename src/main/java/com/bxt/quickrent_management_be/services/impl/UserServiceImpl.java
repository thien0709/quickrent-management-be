package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.common.utils.EnumUtils;
import com.bxt.quickrent_management_be.dto.enums.Role;
import com.bxt.quickrent_management_be.dto.request.RegisterRequest;
import com.bxt.quickrent_management_be.dto.response.RegisterResponse;
import com.bxt.quickrent_management_be.dto.response.UserResponse;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.UserMapper;
import com.bxt.quickrent_management_be.repositories.RefreshTokenRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.CloudinaryService;
import com.bxt.quickrent_management_be.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepo;
    private final RefreshTokenRepository refreshTokenRepository;
    private final CloudinaryService cloudinaryService;
    private final BCryptPasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    public RegisterResponse addUser(RegisterRequest u, MultipartFile avatar) {
        if (userRepo.existsByUsername(u.getUsername())) {
            throw new BusinessException(ErrorCode.USERNAME_EXISTED, "Username đã tồn tại");
        }
        if (u.getEmail() != null && !u.getEmail().isBlank() && userRepo.existsByEmail(u.getEmail())) {
            throw new BusinessException(ErrorCode.EMAIL_EXISTED, "Email đã tồn tại");
        }

        String avatarUrl = (avatar != null && !avatar.isEmpty()) ? cloudinaryService.uploadFile(avatar) : null;

        User user = userMapper.toEntity(u);
        user.setPassword(passwordEncoder.encode(u.getPassword()));
        user.setCreatedAt(Instant.now());
        user.setIsActive(true);
        user.setAvatarUrl(avatarUrl);

        if (StringUtils.hasText(u.getRole())) {
            user.setRole(EnumUtils.parseOrThrow(Role.class, u.getRole(), ErrorCode.INVALID_REQUEST));
        } else {
            user.setRole(Role.USER);
        }

        return userMapper.toRegisterResponse(userRepo.save(user));
    }

    @Override
    public RegisterResponse editProfile(Long id, RegisterRequest req, MultipartFile avatar) {
        User user = findActiveUserById(id);

        if (req.getUsername() != null && !req.getUsername().equals(user.getUsername()) && userRepo.existsByUsername(req.getUsername())) {
            throw new BusinessException(ErrorCode.USERNAME_EXISTED, "Username đã tồn tại");
        }
        if (req.getEmail() != null && !req.getEmail().equals(user.getEmail()) && userRepo.existsByEmail(req.getEmail())) {
            throw new BusinessException(ErrorCode.EMAIL_EXISTED, "Email đã tồn tại");
        }
        String avatarUrl = (avatar != null && !avatar.isEmpty()) ? cloudinaryService.uploadFile(avatar) : null;

        if (StringUtils.hasText(req.getUsername())) user.setUsername(req.getUsername());
        if (StringUtils.hasText(req.getEmail())) user.setEmail(req.getEmail());
        if (StringUtils.hasText(req.getFullName())) user.setFullName(req.getFullName());
        if (StringUtils.hasText(req.getPhoneNumber())) user.setPhoneNumber(req.getPhoneNumber());
        if (avatarUrl != null) user.setAvatarUrl(avatarUrl);

        return userMapper.toRegisterResponse(userRepo.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getUsers(Map<String, String> params) {
        String roleStr = params.get("role");
        String isActiveStr = params.get("isActive");

        if (StringUtils.hasText(roleStr)) {
            Role role = EnumUtils.parseOrThrow(Role.class, roleStr, ErrorCode.INVALID_REQUEST);
            if (StringUtils.hasText(isActiveStr)) {
                boolean isActive = Boolean.parseBoolean(isActiveStr);
                return userMapper.toResponseList(userRepo.findByRoleAndIsActiveAndDeletedAtIsNull(role, isActive));
            } else {
                return userMapper.toResponseList(userRepo.findByRoleAndDeletedAtIsNull(role));
            }
        }

        return userMapper.toResponseList(userRepo.findAllByDeletedAtIsNull());
    }

    @Override
    public boolean deleteUser(Long id) {
        User user = findActiveUserById(id);
        Instant now = Instant.now();
        user.setIsActive(false);
        user.setDeletedAt(now);
        userRepo.save(user);
        refreshTokenRepository.revokeAllActiveByUserId(id, now);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return userMapper.toResponse(findActiveUserById(id));
    }

    @Override
    public boolean blockUser(Long userId) {
        User user = findActiveUserById(userId);
        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new BusinessException(ErrorCode.ACCOUNT_BLOCKED, "User is already blocked");
        }
        user.setIsActive(false);
        userRepo.save(user);
        refreshTokenRepository.revokeAllActiveByUserId(userId, Instant.now());
        return true;
    }

    @Override
    public boolean unblockUser(Long userId) {
        User user = findActiveUserById(userId);
        user.setIsActive(true);
        userRepo.save(user);
        return true;
    }

    @Override
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        User user = findActiveUserById(userId);
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS, "Mật khẩu cũ không đúng");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepo.save(user);
        refreshTokenRepository.revokeAllActiveByUserId(userId, Instant.now());
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserByUsername(String username) {
        User user = userRepo.findByUsernameAndDeletedAtIsNull(username)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found"));
        return userMapper.toResponse(user);
    }

    @Override
    public boolean updateLocation(Long id, Map<String, BigDecimal> location) {
        User user = findActiveUserById(id);
        BigDecimal latitude = location.get("lat");
        BigDecimal longitude = location.get("lng");
        if (latitude == null || longitude == null) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Latitude and longitude must be provided");
        }
        user.setLatitude(latitude);
        user.setLongitude(longitude);
        userRepo.save(user);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserNameById(Long id) {
        return this.getUserById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, BigDecimal> getUserLocation(Long id) {
        User user = findActiveUserById(id);
        if (user.getLatitude() == null || user.getLongitude() == null) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Location data not available for this user");
        }
        return Map.of("lat", user.getLatitude(), "lng", user.getLongitude());
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, UserResponse> getUsersByIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return userRepo.findAllById(ids).stream()
                .filter(u -> u.getDeletedAt() == null)
                .map(userMapper::toResponse)
                .collect(Collectors.toMap(UserResponse::getId, u -> u));
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepo.findByUsernameAndDeletedAtIsNull(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        Set<GrantedAuthority> authorities = new HashSet<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                Boolean.TRUE.equals(user.getIsActive()),
                true,
                true,
                true,
                authorities
        );
    }

    private User findActiveUserById(Long id) {
        return userRepo.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found"));
    }
}
