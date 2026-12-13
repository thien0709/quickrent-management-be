package com.bxt.quickrent_management_be.controllers.server;

import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.response.TransportServiceResponse;
import com.bxt.quickrent_management_be.dto.request.TransportServiceRequest;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.TransportServiceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/transport-services")
public class TransportServiceController {

    @Autowired private TransportServiceService transportServiceService;
    @Autowired private UserRepository userRepository;

    private static final DateTimeFormatter DATETIME_LOCAL_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    /* -------------------- LIST -------------------- */
    @GetMapping
    public String list(Model model) {
        List<TransportServiceResponse> services = transportServiceService.getAllTransportServices();
        model.addAttribute("transportServices", services);

        // Chuẩn bị map driverId -> User để list có thể hiển thị tên/email tài xế
        Set<Long> driverIds = services.stream()
                .map(TransportServiceResponse::getDriverId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, User> driversById = driverIds.isEmpty()
                ? Collections.emptyMap()
                : userRepository.findAllById(driverIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));
        model.addAttribute("driversById", driversById);

        return "pages/transport_services/list";
    }

    /* -------------------- CREATE FORM -------------------- */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        TransportServiceRequest req = new TransportServiceRequest();
        prepareFormModel(model, req, false, null);
        return "pages/transport_services/form";
    }

    /* -------------------- CREATE SUBMIT -------------------- */
    @PostMapping
    public String create(@Valid @ModelAttribute("transportService") TransportServiceRequest request,
                         BindingResult bindingResult,
                         @RequestParam(value = "departDateTime", required = false) String departDateTime,
                         Model model,
                         RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            prepareFormModel(model, request, false, departDateTime);
            return "pages/transport_services/form";
        }
        try {
            setDepartInstantFromString(request, departDateTime);
            transportServiceService.createTransportService(request);
            ra.addFlashAttribute("success", "Tạo dịch vụ vận chuyển thành công!");
            return "redirect:/admin/transport-services";
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            prepareFormModel(model, request, false, departDateTime);
            return "pages/transport_services/form";
        } catch (Exception e) {
            model.addAttribute("error", "Lỗi: " + e.getMessage());
            prepareFormModel(model, request, false, departDateTime);
            return "pages/transport_services/form";
        }
    }

    /* -------------------- EDIT FORM -------------------- */
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        try {
            TransportServiceResponse resp = transportServiceService.getTransportServiceById(id);
            // Bơm dữ liệu vào form (dùng response để hiển thị)
            prepareFormModel(model, resp, true, null);
            // Nếu có departTime, format ra string cho input datetime-local
            if (resp.getDepartTime() != null) {
                String departDateTime = DATETIME_LOCAL_FMT
                        .withZone(ZoneId.systemDefault())
                        .format(resp.getDepartTime());
                model.addAttribute("departDateTime", departDateTime);
            }
            return "pages/transport_services/form";
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/transport-services";
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Không tìm thấy dịch vụ với ID: " + id);
            return "redirect:/admin/transport-services";
        }
    }

    /* -------------------- EDIT SUBMIT -------------------- */
    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("transportService") TransportServiceRequest request,
                         BindingResult bindingResult,
                         @RequestParam(value = "departDateTime", required = false) String departDateTime,
                         Model model,
                         RedirectAttributes ra) {

        if (bindingResult.hasErrors()) {
            prepareFormModel(model, request, true, departDateTime);
            return "pages/transport_services/form";
        }

        try {
            setDepartInstantFromString(request, departDateTime);
            transportServiceService.updateTransportService(id, request);
            ra.addFlashAttribute("success", "Cập nhật thành công!");
            return "redirect:/admin/transport-services";
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            prepareFormModel(model, request, true, departDateTime);
            return "pages/transport_services/form";
        } catch (Exception e) {
            model.addAttribute("error", "Lỗi: " + e.getMessage());
            prepareFormModel(model, request, true, departDateTime);
            return "pages/transport_services/form";
        }
    }

    /* -------------------- DELETE -------------------- */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            transportServiceService.deleteTransportService(id);
            ra.addFlashAttribute("success", "Xóa thành công!");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi khi xóa: " + e.getMessage());
        }
        return "redirect:/admin/transport-services";
    }

    /* -------------------- Helpers -------------------- */

    private void prepareFormModel(Model model, Object transportServiceObj, boolean isEdit, String departDateTimeRaw) {
        model.addAttribute("transportService", transportServiceObj);
        model.addAttribute("isEdit", isEdit);
        model.addAttribute("formAction",
                isEdit ? "/admin/transport-services/" + getIdIfAny(transportServiceObj) : "/admin/transport-services");

        // Drivers & statuses
        List<User> drivers = userRepository.findAll();
        model.addAttribute("drivers", drivers);
        model.addAttribute("statuses", TransportStatus.values());

        // currentDriverId dùng cho chọn tài xế (tránh truy cập nested driver trong template)
        Long currentDriverId = null;
        try {
            var m = transportServiceObj.getClass().getMethod("getDriverId");
            Object v = m.invoke(transportServiceObj);
            if (v instanceof Long l) currentDriverId = l;
        } catch (Exception ignored) { /* không có phương thức getDriverId */ }
        model.addAttribute("currentDriverId", currentDriverId);

        // departDateTime string (yyyy-MM-dd'T'HH:mm) để bind vào input datetime-local
        if (departDateTimeRaw != null && !departDateTimeRaw.isBlank()) {
            model.addAttribute("departDateTime", departDateTimeRaw);
        } else {
            // nếu object là response và có sẵn departTime, format ra string
            if (transportServiceObj instanceof TransportServiceResponse resp && resp.getDepartTime() != null) {
                String s = DATETIME_LOCAL_FMT.withZone(ZoneId.systemDefault()).format(resp.getDepartTime());
                model.addAttribute("departDateTime", s);
            } else {
                model.addAttribute("departDateTime", "");
            }
        }
    }

    private Long getIdIfAny(Object obj) {
        try {
            return (Long) obj.getClass().getMethod("getId").invoke(obj);
        } catch (Exception ignored) {
            return null;
        }
    }

    private void setDepartInstantFromString(TransportServiceRequest request, String departDateTime) {
        if (departDateTime == null || departDateTime.isBlank()) {
            request.setDepartTime((Instant) null);
            return;
        }
        try {
            LocalDateTime ldt = LocalDateTime.parse(departDateTime, DATETIME_LOCAL_FMT);
            Instant instant = ldt.atZone(ZoneId.systemDefault()).toInstant();
            request.setDepartTime(instant);
        } catch (DateTimeParseException e) {
            throw new BusinessException(null, "Định dạng ngày giờ khởi hành không hợp lệ (yyyy-MM-dd'T'HH:mm)");
        }
    }
}
