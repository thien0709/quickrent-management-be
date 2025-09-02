package com.bxt.quickrent_management_be.controllers.server;

import com.bxt.quickrent_management_be.dto.reponse.RegisterResponse;
import com.bxt.quickrent_management_be.dto.reponse.UserResponse;
import com.bxt.quickrent_management_be.dto.request.RegisterRequest;
import com.bxt.quickrent_management_be.services.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class UserController {

    private final UserService userService;
    public UserController(UserService userService) {
        this.userService = userService;
    }


    @GetMapping({"", "/"})
    public String root() {
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal) {
        model.addAttribute("pageTitle", "Admin Dashboard");
        model.addAttribute("displayName", principal != null ? principal.getName() : "Admin");
        model.addAttribute("totalUsers", 0);
        model.addAttribute("totalItems", 0);
        model.addAttribute("totalOrders", 0);
        model.addAttribute("totalTransports", 0);
        return "pages/dashboard";
    }

    @GetMapping("/login")
    public String loginView() {
        return "pages/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        if (!model.containsAttribute("registerRequest")) {
            model.addAttribute("registerRequest", new RegisterRequest());
        }
        return "pages/register";
    }

    @PostMapping("/register")
    public String registerSubmit(
            @Valid @ModelAttribute("registerRequest") RegisterRequest registerRequest,
            BindingResult bindingResult,
            @RequestParam(value = "avatar", required = false) MultipartFile avatar,
            RedirectAttributes redirect
    ) {
        if (bindingResult.hasErrors()) {
            redirect.addFlashAttribute("org.springframework.validation.BindingResult.registerRequest", bindingResult);
            redirect.addFlashAttribute("registerRequest", registerRequest);
            return "redirect:/admin/register";
        }

        RegisterResponse result = userService.addUser(registerRequest, avatar);
        if (result == null) {
            redirect.addFlashAttribute("error", "Đăng ký không thành công. Vui lòng thử lại.");
            return "redirect:/admin/register";
        }

        redirect.addFlashAttribute("success", "Tạo tài khoản thành công.");
        return "redirect:/admin/manage-user";
    }

    @GetMapping("/manage-user")
    public String manageUserView(@RequestParam Map<String, String> params, Model model) {
        List<UserResponse> users = userService.getUsers(params);
        model.addAttribute("users", users != null ? users : List.of());
         model.addAttribute("params", params);
        return "pages/manage_user";
    }

    @PostMapping("/manage-user/delete/{id}")
    public String deleteUser(@PathVariable("id") Long id, RedirectAttributes redirect) {
        boolean success = userService.deleteUser(id);
        if (success) {
            redirect.addFlashAttribute("success", "Đã xóa người dùng #" + id);
        } else {
            redirect.addFlashAttribute("error", "Không thể xóa người dùng #" + id);
        }
        return "redirect:/admin/manage-user";
    }

    @PostMapping("/manage-user/block-user/{id}")
    public String blockUser(@PathVariable("id") Long id, RedirectAttributes redirect) {
        boolean blockedUser = userService.blockUser(id);
        if (blockedUser) {
            redirect.addFlashAttribute("success", "Đã khóa người dùng #" + id);
        } else {
            redirect.addFlashAttribute("error", "Không thể khóa người dùng #" + id);
        }
        return "redirect:/admin/manage-user";
    }
}
