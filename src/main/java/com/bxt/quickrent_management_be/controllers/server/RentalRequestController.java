package com.bxt.quickrent_management_be.controllers.server;

import com.bxt.quickrent_management_be.dto.enums.PaymentMethod;
import com.bxt.quickrent_management_be.dto.enums.RentalStatus;
import com.bxt.quickrent_management_be.dto.request.RentalRequestRequest;
import com.bxt.quickrent_management_be.dto.response.ItemResponse;
import com.bxt.quickrent_management_be.dto.response.RentalRequestResponse;
import com.bxt.quickrent_management_be.dto.response.UserResponse;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.services.ItemService;
import com.bxt.quickrent_management_be.services.RentalRequestService;
import com.bxt.quickrent_management_be.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/rental-requests")
@RequiredArgsConstructor
public class RentalRequestController {

    private final RentalRequestService rentalRequestService;
    private final UserService userService;
    private final ItemService itemService;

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
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Định dạng ngày giờ không hợp lệ");
        }
    }

    private void validateRentalRequest(RentalRequestRequest request) {
        if (request.getRentalStartTime() != null && request.getRentalEndTime() != null) {
            if (request.getRentalStartTime().isAfter(request.getRentalEndTime())) {
                throw new BusinessException(ErrorCode.INVALID_REQUEST, "Thời gian bắt đầu không thể sau thời gian kết thúc");
            }
        }
    }

    private void loadFormData(Model model) {
        List<UserResponse> users = userService.getUsers(Map.of());
        List<ItemResponse> items = itemService.getAllActiveItems();

        model.addAttribute("users", users);
        model.addAttribute("items", items);
        model.addAttribute("statuses", RentalStatus.values());
        model.addAttribute("paymentMethods", PaymentMethod.values());
    }
}
