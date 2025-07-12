package com.bxt.quickrent_management_be.controllers.server;

import com.bxt.quickrent_management_be.dto.request.RegisterRequest;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.services.CloudinaryService;
import com.bxt.quickrent_management_be.services.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private CloudinaryService cloudinaryService;

    // Trang đăng nhập
    @GetMapping("/login")
    public String loginView() {
        return "pages/login";
    }

    // Trang đăng ký
    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "pages/register";
    }

    // Xử lý form đăng ký
    @PostMapping("/register")
    public String registerSubmit(
            @ModelAttribute RegisterRequest registerRequest,
            HttpSession session
    ) {
        // Tạo User từ DTO
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPassword(registerRequest.getPassword());
        user.setFullName(registerRequest.getFullName());
        user.setPhone(registerRequest.getPhone());
        user.setEmail(registerRequest.getEmail());
        user.setRole(registerRequest.getRole());
        user.setAvatarUrl(this.cloudinaryService.uploadFile(registerRequest.getAvatar()));

        // Lưu user
        userService.addUser(user);
        return "redirect:/manage-user";
    }

    // Trang quản lý user
    @GetMapping("/manage-user")
    public String manageUserView(@RequestParam Map<String, String> params, Model model) {
        List<User> users = userService.getUsers(params);
        model.addAttribute("users", users);
        model.addAttribute("params", params);
        return "manage_user";
    }

    // Xóa user
    @PostMapping("/manage-user/delete/{id}")
    public String deleteUser(@PathVariable("id") Long id) {
        boolean success = userService.deleteUser(id);
        if (success) {
            return "redirect:/manage-user";
        }
        return "error"; // trả về trang lỗi nếu xóa thất bại
    }

    // Khóa user
    @PostMapping("/manage-user/block-user/{id}")
    public String blockUser(@PathVariable("id") Long id) {
        User blockedUser = userService.blockUser(id);
        if (blockedUser != null) {
            return "redirect:/manage-user";
        }
        return "error"; // trả về trang lỗi nếu không khóa được
    }
}