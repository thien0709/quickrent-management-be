package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.reponse.LoginResponse;
import com.bxt.quickrent_management_be.dto.reponse.RegisterResponse;
import com.bxt.quickrent_management_be.dto.reponse.UserResponse;
import com.bxt.quickrent_management_be.dto.request.RegisterRequest;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.UserMapper;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.CloudinaryService;
import com.bxt.quickrent_management_be.services.UserService;
import com.bxt.quickrent_management_be.security.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository userRepo;
    @Autowired
    private CloudinaryService cloudinaryService;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;
    @Autowired
    private UserMapper userMapper;

    @Override
    public UserResponse getUserByUserName(String username) {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND,  "User not found"));

        return userMapper.toResponse(user);
    }

    @Override
    public RegisterResponse addUser(RegisterRequest u, MultipartFile avatar) {
        if (userRepo.existsByUsername(u.getUsername())) {
            throw new BusinessException(ErrorCode.USERNAME_EXISTED, "Username đã tồn tại");
        }

        if (userRepo.existsByEmail(u.getEmail())) {
            throw new BusinessException(ErrorCode.EMAIL_EXISTED, "Email đã tồn tại");
        }
        String avatarUrl = null;
        if (avatar != null && !avatar.isEmpty()) {
            avatarUrl = cloudinaryService.uploadFile(avatar);
        }
        User user = userMapper.toEntity(u);
        user.setPassword(passwordEncoder.encode(u.getPassword()));
        user.setCreatedAt(Instant.now());
        user.setIsActive(true);
        user.setAvatarUrl(avatarUrl);

        if (u.getRole() == null || u.getRole().isBlank()) {
            user.setRole("USER");
        } else {
            user.setRole(u.getRole());
        }
        userRepo.save(user);
        return userMapper.toRegisterResponse(user);
    }

    @Override
    public RegisterResponse editProfile(Long id, RegisterRequest req) {
        User user = userRepo.findByUsername(req.getUsername())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "Tài khoản không tồn tại"));

        if (userRepo.existsByUsernameAndIdNot(req.getUsername(), id)) {
            throw new BusinessException(ErrorCode.USERNAME_EXISTED, "Username đã tồn tại");
        }

        if (userRepo.existsByEmailAndIdNot(req.getEmail(), id)) {
            throw new BusinessException(ErrorCode.EMAIL_EXISTED, "Email đã tồn tại");
        }
        if (req.getUsername() != null && !req.getUsername().isBlank()) {
            user.setUsername(req.getUsername());
        }

        if (req.getEmail() != null && !req.getEmail().isBlank()) {
            user.setEmail(req.getEmail());
        }

        if (req.getFullName() != null && !req.getFullName().isBlank()) {
            user.setFullName(req.getFullName());
        }

        if (req.getPhoneNumber() != null && !req.getPhoneNumber().isBlank()) {
            user.setPhoneNumber(req.getPhoneNumber());
        }

        User savedUser = userRepo.save(user);
        return userMapper.toRegisterResponse(savedUser);
    }

    @Override
    public LoginResponse authenticateForClient(String username, String password) throws Exception {

        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS, "Invalid password");
        }

        String token = JwtUtils.generateAccessToken(user.getUsername(), user.getId());
        String refreshToken = JwtUtils.generateRefreshToken(user.getUsername(), user.getId());

        LoginResponse response = new LoginResponse();
        response.setAccessToken(token);
        response.setUsername(user.getUsername());
        response.setRefreshToken(refreshToken);
        response.setRole(user.getRole());

        return response;
    }

    @Override
    public List<UserResponse> getUsers(Map<String, String> params) {
        String role = params.get("role");
        String isActive = params.get("isActive");

        List<User> users;

        if (role != null && isActive != null) {
            users = userRepo.findByRoleAndIsActive(role, Boolean.parseBoolean(isActive));
        } else if (role != null) {
            users = userRepo.findByRole(role);
        } else {
            users = userRepo.findAll();
        }

        return userMapper.toResponseList(users);
    }


    @Override
    public boolean deleteUser(Long id) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found"));

        userRepo.delete(user);
        return true;
    }

    @Override
    public UserResponse getUserById(Long id) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found"));

        return userMapper.toResponse(user);
    }

    @Override
    public boolean blockUser(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found"));

        if (!user.getIsActive()) {
            throw new BusinessException(ErrorCode.ACCOUNT_BLOCKED,  "User is already blocked");
        }

        user.setIsActive(false);
        userRepo.save(user);
        return true;
    }

    @Override
    public boolean unblockUser(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found"));

        user.setIsActive(true);
        userRepo.save(user);
        return true;
    }



    @Override
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found"));

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS, "Mật khẩu cũ không đúng");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepo.save(user);

        return true;
    }

    @Override
    public List<UserResponse> findByRole(String role) {
        return List.of();
    }

    @Override
    public UserResponse getUserByUsername(String username) {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found"));

        return userMapper.toResponse(user);
    }

    @Override
    public boolean updateLocation(Long id, Map<String, BigDecimal> location) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found"));

        if (location == null || location.isEmpty()) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Invalid location data");
        }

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
    public UserResponse getUserNameById(Long id) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found"));
        return userMapper.toResponse(user);
    }

    @Override
    public Map<String, BigDecimal> getUserLocation(Long id) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found"));

        if (user.getLatitude() == null || user.getLongitude() == null) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Location data not available for this user");
        }

        return Map.of(
                "lat", user.getLatitude(),
                "lng", user.getLongitude()
        );
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "Invalid username"));

        Set<GrantedAuthority> authorities = new HashSet<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole()));

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                authorities
        );
    }

}