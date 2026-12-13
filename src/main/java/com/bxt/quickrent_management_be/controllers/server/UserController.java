package com.bxt.quickrent_management_be.controllers.server;

import com.bxt.quickrent_management_be.dto.enums.ItemAvailability;
import com.bxt.quickrent_management_be.dto.enums.PaymentStatus;
import com.bxt.quickrent_management_be.dto.enums.RentalStatus;
import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.reponse.RegisterResponse;
import com.bxt.quickrent_management_be.dto.reponse.UserResponse;
import com.bxt.quickrent_management_be.dto.request.RegisterRequest;
import com.bxt.quickrent_management_be.repositories.*;
import com.bxt.quickrent_management_be.services.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Controller
@RequestMapping("/admin")
public class UserController {

    private final UserService userService;

    @Autowired
    private RentalRequestRepository rentalRequestRepository;
    @Autowired
    private RentalTransactionRepository rentalTransactionRepository;
    @Autowired
    private TransportServiceRepository transportServiceRepository;
    @Autowired
    private ItemRepository itemRepository;
    @Autowired
    private UserRepository userRepository;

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

        // Load real data from database
        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("totalItems", itemRepository.count());
        model.addAttribute("totalOrders", rentalRequestRepository.count());
        model.addAttribute("totalTransports", transportServiceRepository.count());

        return "pages/dashboard";
    }

    // API endpoints for chart data
    @GetMapping("/api/rental-status-stats")
    @ResponseBody
    public Map<String, Long> getRentalStatusStats() {
        Map<String, Long> stats = new HashMap<>();
        for (RentalStatus status : RentalStatus.values()) {
            Long count = rentalRequestRepository.countByStatus(status);
            stats.put(status.name(), count != null ? count : 0L);
        }
        return stats;
    }

    @GetMapping("/api/payment-status-stats")
    @ResponseBody
    public Map<String, Long> getPaymentStatusStats() {
        Map<String, Long> stats = new HashMap<>();
        for (PaymentStatus status : PaymentStatus.values()) {
            Long count = rentalTransactionRepository.countByPaymentStatus(status);
            stats.put(status.name(), count != null ? count : 0L);
        }
        return stats;
    }

    @GetMapping("/api/transport-status-stats")
    @ResponseBody
    public Map<String, Long> getTransportStatusStats() {
        Map<String, Long> stats = new HashMap<>();

        try {
            for (TransportStatus status : TransportStatus.values()) {
                Long count = transportServiceRepository.countByStatus(status);
                stats.put(status.name(), count != null ? count : 0L);
            }

            // Log để debug
            System.out.println("Transport stats: " + stats);

            // Remove any null or invalid keys
            stats.entrySet().removeIf(entry ->
                    entry.getKey() == null ||
                            entry.getKey().equals("null") ||
                            entry.getKey().equals("undefined") ||
                            entry.getKey().trim().isEmpty()
            );

        } catch (Exception e) {
            System.err.println("Error getting transport stats: " + e.getMessage());
            e.printStackTrace();

            // Return safe empty stats on error
            for (TransportStatus status : TransportStatus.values()) {
                stats.put(status.name(), 0L);
            }
        }

        return stats;
    }

    @GetMapping("/api/item-availability-stats")
    @ResponseBody
    public Map<String, Long> getItemAvailabilityStats() {
        Map<String, Long> stats = new HashMap<>();
        for (ItemAvailability availability : ItemAvailability.values()) {
            Long count = itemRepository.countByAvailabilityStatus(availability);
            stats.put(availability.name(), count != null ? count : 0L);
        }
        return stats;
    }

    @GetMapping("/api/revenue-stats")
    @ResponseBody
    public Map<String, Object> getRevenueStats() {
        Map<String, Object> result = new HashMap<>();

        try {

            List<Map<String, Object>> rentalRevenue = new ArrayList<>();
            List<Map<String, Object>> transportRevenue = new ArrayList<>();
            List<String> labels = new ArrayList<>();


            LocalDate now = LocalDate.now();
            for (int i = 5; i >= 0; i--) {
                LocalDate monthStart = now.minusMonths(i).withDayOfMonth(1);
                LocalDate monthEnd = monthStart.withDayOfMonth(monthStart.lengthOfMonth());

                Instant startInstant = monthStart.atStartOfDay(ZoneId.systemDefault()).toInstant();
                Instant endInstant = monthEnd.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant();

                String monthLabel = monthStart.format(DateTimeFormatter.ofPattern("MM/yyyy"));
                labels.add("Tháng " + monthStart.getMonthValue());

                Double rentalAmount = rentalTransactionRepository.sumAmountByDateRange(startInstant, endInstant);
                rentalRevenue.add(Map.of(
                        "month", monthLabel,
                        "amount", rentalAmount != null ? rentalAmount / 1000.0 : 0.0
                ));


                Double transportAmount = transportServiceRepository.sumDeliveryFeeByDateRange(startInstant, endInstant);
                transportRevenue.add(Map.of(
                        "month", monthLabel,
                        "amount", transportAmount != null ? transportAmount / 1000.0 : 0.0
                ));
            }

            result.put("labels", labels);
            result.put("rentalRevenue", rentalRevenue.stream().map(m -> m.get("amount")).toArray());
            result.put("transportRevenue", transportRevenue.stream().map(m -> m.get("amount")).toArray());
            result.put("success", true);

        } catch (Exception e) {
            System.err.println("Error calculating revenue stats: " + e.getMessage());
            e.printStackTrace();


            result.put("labels", Arrays.asList("Tháng 1", "Tháng 2", "Tháng 3", "Tháng 4", "Tháng 5", "Tháng 6"));
            result.put("rentalRevenue", Arrays.asList(0, 0, 0, 0, 0, 0));
            result.put("transportRevenue", Arrays.asList(0, 0, 0, 0, 0, 0));
            result.put("success", false);
            result.put("error", e.getMessage());
        }

        return result;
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