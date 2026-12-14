package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.common.dto.ApiResponse;
import com.bxt.quickrent_management_be.common.utils.PaginationUtils;
import com.bxt.quickrent_management_be.common.validation.OnCreate;
import com.bxt.quickrent_management_be.dto.request.TransportPassengerRequest;
import com.bxt.quickrent_management_be.dto.response.PageResponse;
import com.bxt.quickrent_management_be.dto.response.TransportPassengerResponse;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.security.utils.SecurityUtils;
import com.bxt.quickrent_management_be.services.TransportPassengerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transport-passengers")
@RequiredArgsConstructor
public class ApiTransportPassengerController {

    private final TransportPassengerService transportPassengerService;

    @PostMapping
    public ResponseEntity<ApiResponse<TransportPassengerResponse>> createTransportPassenger(
            @RequestBody @Validated(OnCreate.class) TransportPassengerRequest transportPassenger,
            @AuthenticationPrincipal JwtPrincipal principal) {
        transportPassenger.setUserId(SecurityUtils.requireUserId(principal));
        TransportPassengerResponse createdTransportPassenger = transportPassengerService.bookRide(transportPassenger);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Đặt chỗ thành công", createdTransportPassenger));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<TransportPassengerResponse>> updateTransportPassenger(
            @PathVariable Long id,
            @RequestBody @Valid TransportPassengerRequest transportPassenger,
            @AuthenticationPrincipal JwtPrincipal principal) {
        TransportPassengerResponse updatedTransportPassenger = transportPassengerService.updateTransportPassenger(id, transportPassenger, principal);
        return ResponseEntity.ok(ApiResponse.ok("Cập nhật thông tin hành khách thành công", updatedTransportPassenger));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TransportPassengerResponse>> getTransportPassengerById(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        TransportPassengerResponse transportPassenger = transportPassengerService.getTransportPassengerById(id, principal);
        return ResponseEntity.ok(ApiResponse.ok(transportPassenger));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTransportPassenger(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        transportPassengerService.deleteTransportPassenger(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Xóa TransportPassenger thành công", null));
    }

    @GetMapping("/owner")
    public ResponseEntity<ApiResponse<PageResponse<TransportPassengerResponse>>> getTransportPassengersOwner(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = SecurityUtils.requireUserId(principal);
        Page<TransportPassengerResponse> result = transportPassengerService.getTransportPassengersOwner(
                userId, PaginationUtils.sanitizePage(page), PaginationUtils.sanitizeSize(size)
        );
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.from(result)));
    }

    @GetMapping("/rental")
    public ResponseEntity<ApiResponse<PageResponse<TransportPassengerResponse>>> getTransportPassengersRental(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = SecurityUtils.requireUserId(principal);
        Page<TransportPassengerResponse> result = transportPassengerService.getTransportPassengersRental(
                userId, PaginationUtils.sanitizePage(page), PaginationUtils.sanitizeSize(size)
        );
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.from(result)));
    }

    @PostMapping("/book")
    public ResponseEntity<ApiResponse<TransportPassengerResponse>> bookRide(
            @RequestBody @Validated(OnCreate.class) TransportPassengerRequest request,
            @AuthenticationPrincipal JwtPrincipal principal) {
        request.setUserId(SecurityUtils.requireUserId(principal));
        TransportPassengerResponse result = transportPassengerService.bookRide(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Đặt chỗ thành công", result));
    }

    @PatchMapping("/{id}/cancel-booking")
    public ResponseEntity<ApiResponse<Void>> cancelBooking(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        transportPassengerService.cancelBooking(id, SecurityUtils.requireUserId(principal));
        return ResponseEntity.ok(ApiResponse.ok("Hủy booking thành công", null));
    }
}
