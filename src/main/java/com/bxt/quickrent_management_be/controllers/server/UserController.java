package com.bxt.quickrent_management_be.controllers.server;

import com.bxt.quickrent_management_be.dto.request.RegisterRequest;
import com.bxt.quickrent_management_be.dto.response.RegisterResponse;
import com.bxt.quickrent_management_be.dto.response.UserResponse;
import com.bxt.quickrent_management_be.services.DashboardService;
import com.bxt.quickrent_management_be.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@Slf4j
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final DashboardService dashboardService;

    @GetMapping({"", "/"})
    public String root() {
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal) {
        model.addAttribute("pageTitle", "Admin Dashboard");
        model.addAttribute("displayName", principal != null ? principal.getName() : "Admin");
        model.addAllAttributes(dashboardService.getSummaryCounts());
        return "pages/dashboard";
    }

    @GetMapping("/api/rental-status-stats")
    @ResponseBody
    public Map<String, Long> getRentalStatusStats() {
        return dashboardService.getRentalStatusStats();
    }

    @GetMapping("/api/payment-status-stats")
    @ResponseBody
    public Map<String, Long> getPaymentStatusStats() {
        return dashboardService.getPaymentStatusStats();
    }

    @GetMapping("/api/transport-status-stats")
    @ResponseBody
    public Map<String, Long> getTransportStatusStats() {
        return dashboardService.getTransportStatusStats();
    }

    @GetMapping("/api/item-availability-stats")
    @ResponseBody
    public Map<String, Long> getItemAvailabilityStats() {
        return dashboardService.getItemAvailabilityStats();
    }

    @GetMapping("/api/revenue-stats")
    @ResponseBody
    public Map<String, Object> getRevenueStats() {
        return dashboardService.getRevenueStats();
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
            RedirectAttributes redirect
    ) {
        if (bindingResult.hasErrors()) {
            redirect.addFlashAttribute("org.springframework.validation.BindingResult.registerRequest", bindingResult);
            redirect.addFlashAttribute("registerRequest", registerRequest);
            return "redirect:/admin/register";
        }

        RegisterResponse result = userService.addUser(registerRequest, null);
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

    @GetMapping("/manage-user/edit/{id}")
    public String editUserForm(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            UserResponse u = userService.getUserById(id);

            RegisterRequest form = new RegisterRequest();
            form.setUsername(u.getUsername());
            form.setEmail(u.getEmail());
            form.setFullName(u.getFullName());
            form.setPhoneNumber(u.getPhoneNumber());

            model.addAttribute("user", u);
            model.addAttribute("form", form);
            return "pages/manage_user_edit";
        } catch (Exception ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/manage-user";
        }
    }

    @PostMapping("/manage-user/edit/{id}")
    public String editUserSubmit(@PathVariable Long id,
                                 @ModelAttribute("form") RegisterRequest form,
                                 RedirectAttributes redirect) {
        try {
            UserResponse current = userService.getUserById(id);
            form.setUsername(current.getUsername());

            userService.editProfile(id, form, null);
            redirect.addFlashAttribute("success", "Đã cập nhật người dùng #" + id);
            return "redirect:/admin/manage-user";
        } catch (Exception ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/manage-user/edit/" + id;
        }
    }

    @PostMapping("/manage-user/block-user/{id}")
    public String blockUser(@PathVariable("id") Long id, RedirectAttributes redirect) {
        try {
            boolean ok = userService.blockUser(id);
            redirect.addFlashAttribute(ok ? "success" : "error",
                    ok ? "Đã khóa người dùng #" + id : "Không thể khóa người dùng #" + id);
        } catch (Exception ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/manage-user";
    }

    @PostMapping("/manage-user/unblock-user/{id}")
    public String unblockUser(@PathVariable("id") Long id, RedirectAttributes redirect) {
        try {
            boolean ok = userService.unblockUser(id);
            redirect.addFlashAttribute(ok ? "success" : "error",
                    ok ? "Đã mở khóa người dùng #" + id : "Không thể mở khóa người dùng #" + id);
        } catch (Exception ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/manage-user";
    }

    @PostMapping("/manage-user/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            boolean ok = userService.deleteUser(id);
            redirect.addFlashAttribute(ok ? "success" : "error",
                    ok ? "Đã xóa người dùng #" + id : "Không thể xóa người dùng #" + id);
        } catch (Exception ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/manage-user";
    }
}
