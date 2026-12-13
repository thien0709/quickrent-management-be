package com.bxt.quickrent_management_be.controllers.server;

import com.bxt.quickrent_management_be.dto.enums.PaymentMethod;
import com.bxt.quickrent_management_be.dto.enums.RentalStatus;
import com.bxt.quickrent_management_be.dto.response.RentalRequestResponse;
import com.bxt.quickrent_management_be.dto.request.RentalRequestRequest;
import com.bxt.quickrent_management_be.entities.Item;
import com.bxt.quickrent_management_be.entities.RentalRequest;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.repositories.ItemRepository;
import com.bxt.quickrent_management_be.repositories.RentalRequestRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.RentalRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@Controller
@RequestMapping("/admin/rental-requests")
public class RentalRequestController {

    @Autowired
    private RentalRequestService rentalRequestService;

    @Autowired
    private RentalRequestRepository rentalRequestRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ItemRepository itemRepository;

    @GetMapping
    public String listRentalRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction,
            Model model) {

        try {
            if (page < 0) page = 0;
            if (size <= 0 || size > 100) size = 10;

            Page<RentalRequestResponse> rentalRequestsPage =
                    rentalRequestService.getAllRentalRequests(page, size, sort, direction);

            model.addAttribute("rentalRequests", rentalRequestsPage);
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", rentalRequestsPage.getTotalPages());
            model.addAttribute("totalElements", rentalRequestsPage.getTotalElements());
            model.addAttribute("size", size);
            model.addAttribute("sort", sort);
            model.addAttribute("direction", direction);

            return "pages/rental_requests/list";
        } catch (Exception e) {
            model.addAttribute("error", "Lỗi khi tải danh sách: " + e.getMessage());
            return "pages/rental_requests/list";
        }
    }

    @PostMapping
    public String createRentalRequest(
            @Valid @ModelAttribute RentalRequestRequest request,
            BindingResult bindingResult,
            @RequestParam(required = false) String startDateTime,
            @RequestParam(required = false) String endDateTime,
            @RequestParam Long renterId,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            loadFormData(model);
            model.addAttribute("isEdit", false);
            return "pages/rental_requests/form";
        }

        try {
            parseAndSetDateTime(request, startDateTime, endDateTime);
            validateRentalRequest(request);
            rentalRequestService.createRentalRequest(request, renterId);
            redirectAttributes.addFlashAttribute("success", "Tạo yêu cầu thuê thành công!");
            return "redirect:/admin/rental-requests";

        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            loadFormData(model);
            model.addAttribute("isEdit", false);
            return "pages/rental_requests/form";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            return "redirect:/admin/rental-requests/new";
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            RentalRequestResponse rentalRequest = rentalRequestService.getRentalRequestById(id);
            loadFormData(model);

            model.addAttribute("rentalRequest", rentalRequest);
            model.addAttribute("isEdit", true);

            return "pages/rental_requests/form";
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/rental-requests";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy yêu cầu thuê với ID: " + id);
            return "redirect:/admin/rental-requests";
        }
    }

    @PostMapping("/{id}")
    public String updateRentalRequest(
            @PathVariable Long id,
            @Valid @ModelAttribute RentalRequestRequest request,
            BindingResult bindingResult,
            @RequestParam(required = false) String startDateTime,
            @RequestParam(required = false) String endDateTime,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            loadFormData(model);
            model.addAttribute("isEdit", true);
            return "pages/rental_requests/form";
        }

        try {
            parseAndSetDateTime(request, startDateTime, endDateTime);
            validateRentalRequest(request);
            rentalRequestService.updateRentalRequest(id, request);
            redirectAttributes.addFlashAttribute("success", "Cập nhật thành công!");
            return "redirect:/admin/rental-requests";

        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            loadFormData(model);
            model.addAttribute("isEdit", true);
            return "pages/rental_requests/form";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            return "redirect:/admin/rental-requests/" + id + "/edit";
        }
    }

    /**
     * Xóa rental request
     */
    @PostMapping("/{id}/delete")
    public String deleteRentalRequest(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            rentalRequestService.deleteRentalRequest(id);
            redirectAttributes.addFlashAttribute("success", "Xóa thành công!");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi khi xóa: " + e.getMessage());
        }
        return "redirect:/admin/rental-requests";
    }

    // Helper methods

    /**
     * Parse và set datetime từ form input
     */
    private void parseAndSetDateTime(RentalRequestRequest request, String startDateTime, String endDateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

        try {
            if (startDateTime != null && !startDateTime.trim().isEmpty()) {
                LocalDateTime localDateTime = LocalDateTime.parse(startDateTime, formatter);
                request.setRentalStartTime(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
            }

            if (endDateTime != null && !endDateTime.trim().isEmpty()) {
                LocalDateTime localDateTime = LocalDateTime.parse(endDateTime, formatter);
                request.setRentalEndTime(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
            }
        } catch (DateTimeParseException e) {
            throw new BusinessException(null, "Định dạng ngày giờ không hợp lệ");
        }
    }

    /**
     * Validate business logic cho rental request
     */
    private void validateRentalRequest(RentalRequestRequest request) {
        if (request.getRentalStartTime() != null && request.getRentalEndTime() != null) {
            if (request.getRentalStartTime().isAfter(request.getRentalEndTime())) {
                throw new BusinessException(null, "Thời gian bắt đầu không thể sau thời gian kết thúc");
            }
        }

        if (request.getTotalPrice() != null && request.getTotalPrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new BusinessException(null, "Giá thuê phải lớn hơn 0");
        }
    }

    /**
     * Load dữ liệu cho form (users, items, enums)
     */
    private void loadFormData(Model model) {
        List<User> users = userRepository.findAll();
        List<Item> items = itemRepository.findAll();

        model.addAttribute("users", users);
        model.addAttribute("items", items);
        model.addAttribute("statuses", RentalStatus.values());
        model.addAttribute("paymentMethods", PaymentMethod.values());
    }
}