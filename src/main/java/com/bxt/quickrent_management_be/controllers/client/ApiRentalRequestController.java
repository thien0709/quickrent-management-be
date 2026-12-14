package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.common.dto.ApiResponse;
import com.bxt.quickrent_management_be.common.utils.PaginationUtils;
import com.bxt.quickrent_management_be.common.validation.OnCreate;
import com.bxt.quickrent_management_be.dto.request.RentalRequestRequest;
import com.bxt.quickrent_management_be.dto.response.PageResponse;
import com.bxt.quickrent_management_be.dto.response.RentalRequestResponse;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.security.utils.SecurityUtils;
import com.bxt.quickrent_management_be.services.RentalRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rental-requests")
@RequiredArgsConstructor
public class ApiRentalRequestController {

    private final RentalRequestService rentalRequestService;

    @PostMapping
    public ResponseEntity<ApiResponse<RentalRequestResponse>> createRentalRequest(
            @RequestBody @Validated(OnCreate.class) RentalRequestRequest rentalRequest,
            @AuthenticationPrincipal JwtPrincipal principal) {
        Long userId = SecurityUtils.requireUserId(principal);
        RentalRequestResponse rental = rentalRequestService.createRentalRequest(rentalRequest, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Tạo yêu cầu thuê thành công", rental));
    }

    @GetMapping("/owner")
    public ResponseEntity<ApiResponse<PageResponse<RentalRequestResponse>>> getRentalRequestByOwner(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = SecurityUtils.requireUserId(principal);
        Page<RentalRequestResponse> result = rentalRequestService.getRentalRequestByUser(
                userId, PaginationUtils.sanitizePage(page), PaginationUtils.sanitizeSize(size)
        );
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.from(result)));
    }

    @GetMapping("/renter")
    public ResponseEntity<ApiResponse<PageResponse<RentalRequestResponse>>> getRentalRequestByRenter(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = SecurityUtils.requireUserId(principal);
        Page<RentalRequestResponse> result = rentalRequestService.getRentalRequestByRenterUser(
                userId, PaginationUtils.sanitizePage(page), PaginationUtils.sanitizeSize(size)
        );
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.from(result)));
    }

    @GetMapping("/renter/on-confirm")
    public ResponseEntity<ApiResponse<List<RentalRequestResponse>>> getRentalRequestByRenterOnConfirm(
            @AuthenticationPrincipal JwtPrincipal principal) {
        Long userId = SecurityUtils.requireUserId(principal);
        List<RentalRequestResponse> result = rentalRequestService.getConfirmedRentalRequestsByRenter(userId);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RentalRequestResponse>> getRentalRequestById(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        RentalRequestResponse rentalRequest = rentalRequestService.getRentalRequestById(id, principal);
        return ResponseEntity.ok(ApiResponse.ok(rentalRequest));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<RentalRequestResponse>> updateRentalRequest(
            @RequestBody @Valid RentalRequestRequest rentalRequest,
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        RentalRequestResponse updated = rentalRequestService.updateRentalRequest(id, rentalRequest, principal);
        return ResponseEntity.ok(ApiResponse.ok("Cập nhật yêu cầu thuê thành công", updated));
    }

    @PatchMapping("/{id}/start")
    public ResponseEntity<ApiResponse<RentalRequestResponse>> startRental(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        RentalRequestResponse updated = rentalRequestService.startRental(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Bắt đầu thuê thành công", updated));
    }

    @PatchMapping("/{id}/confirm")
    public ResponseEntity<ApiResponse<RentalRequestResponse>> confirmRentalRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        RentalRequestResponse updated = rentalRequestService.confirmRentalRequest(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Xác nhận yêu cầu thuê thành công", updated));
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<RentalRequestResponse>> rejectRentalRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        RentalRequestResponse updated = rentalRequestService.rejectRentalRequest(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Từ chối yêu cầu thuê thành công", updated));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<RentalRequestResponse>> cancelRentalRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        RentalRequestResponse updated = rentalRequestService.cancelRentalRequest(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Hủy yêu cầu thuê thành công", updated));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<RentalRequestResponse>> completeRentalRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        RentalRequestResponse updated = rentalRequestService.completeRentalRequest(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Hoàn tất yêu cầu thuê thành công", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRentalRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        rentalRequestService.deleteRentalRequest(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Xóa RentalRequest thành công", null));
    }
}
