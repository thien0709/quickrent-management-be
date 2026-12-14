package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.common.dto.ApiResponse;
import com.bxt.quickrent_management_be.common.utils.PaginationUtils;
import com.bxt.quickrent_management_be.common.validation.OnCreate;
import com.bxt.quickrent_management_be.dto.request.TransportServiceRequest;
import com.bxt.quickrent_management_be.dto.response.PageResponse;
import com.bxt.quickrent_management_be.dto.response.TransportPackageResponse;
import com.bxt.quickrent_management_be.dto.response.TransportPassengerResponse;
import com.bxt.quickrent_management_be.dto.response.TransportServiceResponse;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.security.utils.SecurityUtils;
import com.bxt.quickrent_management_be.services.TransportServiceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transport-services")
@RequiredArgsConstructor
public class ApiTransportServiceController {

    private final TransportServiceService transportServiceService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TransportServiceResponse>> getTransportServiceById(@PathVariable Long id) {
        TransportServiceResponse transportService = transportServiceService.getTransportServiceById(id);
        return ResponseEntity.ok(ApiResponse.ok(transportService));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<TransportServiceResponse>>> getAllTransportServices(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<TransportServiceResponse> result = transportServiceService.getTransportServicesPage(
                PaginationUtils.sanitizePage(page),
                PaginationUtils.sanitizeSize(size)
        );
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TransportServiceResponse>> createTransportService(
            @RequestBody @Validated(OnCreate.class) TransportServiceRequest transportService,
            @AuthenticationPrincipal JwtPrincipal principal) {
        TransportServiceResponse created = transportServiceService.createTransportService(transportService, principal);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Tạo chuyến vận chuyển thành công", created));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<TransportServiceResponse>> updateTransportService(
            @PathVariable Long id,
            @RequestBody @Valid TransportServiceRequest transportService,
            @AuthenticationPrincipal JwtPrincipal principal) {
        TransportServiceResponse updated = transportServiceService.updateTransportService(id, transportService, principal);
        return ResponseEntity.ok(ApiResponse.ok("Cập nhật chuyến vận chuyển thành công", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTransportService(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        transportServiceService.deleteTransportService(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Xóa TransportService thành công", null));
    }

    @PatchMapping("/{id}/confirm")
    public ResponseEntity<ApiResponse<TransportServiceResponse>> confirmTrip(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        Long driverId = SecurityUtils.requireUserId(principal);
        TransportServiceResponse result = transportServiceService.confirmTrip(id, driverId);
        return ResponseEntity.ok(ApiResponse.ok("Xác nhận chuyến đi thành công", result));
    }

    @PatchMapping("/{id}/start")
    public ResponseEntity<ApiResponse<TransportServiceResponse>> startTrip(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        Long driverId = SecurityUtils.requireUserId(principal);
        TransportServiceResponse result = transportServiceService.startTrip(id, driverId);
        return ResponseEntity.ok(ApiResponse.ok("Bắt đầu chuyến đi thành công", result));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<TransportServiceResponse>> completeTrip(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        Long driverId = SecurityUtils.requireUserId(principal);
        TransportServiceResponse result = transportServiceService.completeTrip(id, driverId);
        return ResponseEntity.ok(ApiResponse.ok("Hoàn thành chuyến đi thành công", result));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<TransportServiceResponse>> cancelTrip(
            @PathVariable Long id,
            @RequestParam(required = false) String reason,
            @AuthenticationPrincipal JwtPrincipal principal) {
        Long driverId = SecurityUtils.requireUserId(principal);
        TransportServiceResponse result = transportServiceService.cancelTrip(id, driverId, reason);
        return ResponseEntity.ok(ApiResponse.ok("Hủy chuyến đi thành công", result));
    }

    @GetMapping("/{id}/bookings-info")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBookingsInfo(@PathVariable Long id) {
        boolean hasBookings = transportServiceService.hasAnyBookings(id);
        return ResponseEntity.ok(ApiResponse.ok(Map.of(
                "hasBookings", hasBookings,
                "canConfirm", hasBookings
        )));
    }

    @GetMapping("/{id}/packages")
    public ResponseEntity<ApiResponse<List<TransportPackageResponse>>> getPackagesByService(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(transportServiceService.getPackagesByServiceId(id, principal)));
    }

    @GetMapping("/{id}/passengers")
    public ResponseEntity<ApiResponse<List<TransportPassengerResponse>>> getPassengersByService(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(transportServiceService.getPassengersByServiceId(id, principal)));
    }
}
