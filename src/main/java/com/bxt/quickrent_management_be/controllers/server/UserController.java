package com.bxt.quickrent_management_be.controllers.server;

import com.bxt.quickrent_management_be.dto.reponse.RegisterResponse;
import com.bxt.quickrent_management_be.dto.reponse.UserResponse;
import com.bxt.quickrent_management_be.dto.request.RegisterRequest;
import com.bxt.quickrent_management_be.services.CloudinaryService;
import com.bxt.quickrent_management_be.services.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private CloudinaryService cloudinaryService;

    @GetMapping("/login")
    public String loginView() {
        return "pages/login";
    }


    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "pages/register";
    }


    @PostMapping("/register")
    public String registerSubmit(
            @ModelAttribute RegisterRequest registerRequest,
            @RequestParam(value = "avatar", required = false) MultipartFile avatar,
            HttpSession session
    ) {
        RegisterResponse result = userService.addUser(registerRequest, avatar);
        if (result == null) {
            session.setAttribute("error", "Đăng ký không thành công. Vui lòng thử lại.");
            return "redirect:/register";
        }
        return "redirect:/manage-user";
    }

    // Trang quản lý user
    @GetMapping("/manage-user")
    public String manageUserView(@RequestParam Map<String, String> params, Model model) {
        List<UserResponse> users = userService.getUsers(params);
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
        boolean blockedUser = userService.blockUser(id);
        if (blockedUser) {
            return "redirect:/manage-user";
        }
        return "error"; // trả về trang lỗi nếu không khóa được
    }
}