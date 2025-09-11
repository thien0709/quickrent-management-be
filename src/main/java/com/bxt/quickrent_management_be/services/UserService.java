package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.reponse.LoginResponse;
import com.bxt.quickrent_management_be.dto.reponse.RegisterResponse;
import com.bxt.quickrent_management_be.dto.reponse.UserResponse;
import com.bxt.quickrent_management_be.dto.request.RegisterRequest;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

// UserService kế thừa UserDetailsService để Spring Security có thể sử dụng
public interface UserService extends UserDetailsService {

    RegisterResponse addUser(RegisterRequest user, MultipartFile avatar);

    RegisterResponse editProfile(Long id, RegisterRequest req);

    List<UserResponse> getUsers(Map<String, String> params);

    boolean deleteUser(Long id);

    UserResponse getUserById(Long id);

    boolean blockUser(Long userId);

    boolean unblockUser(Long userId);

    boolean changePassword(Long userId, String oldPassword, String newPassword);

    UserResponse getUserByUsername(String username);

    boolean updateLocation(Long id, Map<String, BigDecimal> location);

    UserResponse getUserNameById(Long id); // Giữ lại phương thức này

    Map<String, BigDecimal> getUserLocation(Long id);

    // Các phương thức không còn cần thiết hoặc đã được xử lý bởi các phương thức khác
    // UserResponse getUserByUserName(String username);
    // LoginResponse authenticateForClient(String username, String password) throws Exception;
    // List<UserResponse> findByRole(String role);
}