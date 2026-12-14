package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.common.dto.ApiResponse;
import com.bxt.quickrent_management_be.common.utils.PaginationUtils;
import com.bxt.quickrent_management_be.common.validation.OnCreate;
import com.bxt.quickrent_management_be.dto.request.TransportPackageRequest;
import com.bxt.quickrent_management_be.dto.response.PageResponse;
import com.bxt.quickrent_management_be.dto.response.TransportPackageResponse;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.security.utils.SecurityUtils;
import com.bxt.quickrent_management_be.services.TransportPackageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transport-packages")
@RequiredArgsConstructor
public class ApiTransportPackageController {

    private final TransportPackageService transportPackageService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<TransportPackageResponse>>> getAllTransportPackages(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<TransportPackageResponse> result = transportPackageService.getTransportPackagesPage(
                PaginationUtils.sanitizePage(page),
                PaginationUtils.sanitizeSize(size)
        );
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TransportPackageResponse>> getTransportPackageById(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        TransportPackageResponse transportPackage = transportPackageService.getTransportPackageById(id, principal);
        return ResponseEntity.ok(ApiResponse.ok(transportPackage));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TransportPackageResponse>> createTransportPackage(
            @RequestBody @Validated(OnCreate.class) TransportPackageRequest transportPackageRequest,
            @AuthenticationPrincipal JwtPrincipal principal) {
        transportPackageRequest.setSenderId(SecurityUtils.requireUserId(principal));
        TransportPackageResponse createdTransportPackage = transportPackageService.requestDelivery(transportPackageRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Tạo yêu cầu vận chuyển thành công", createdTransportPackage));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<TransportPackageResponse>> updateTransportPackage(
            @PathVariable Long id,
            @RequestBody @Valid TransportPackageRequest transportPackageRequest,
            @AuthenticationPrincipal JwtPrincipal principal) {
        TransportPackageResponse updatedTransportPackage = transportPackageService.updateTransportPackage(id, transportPackageRequest, principal);
        return ResponseEntity.ok(ApiResponse.ok("Cập nhật gói hàng thành công", updatedTransportPackage));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTransportPackage(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        transportPackageService.deleteTransportPackage(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Xóa TransportPackage thành công", null));
    }

    @GetMapping("/owner")
    public ResponseEntity<ApiResponse<PageResponse<TransportPackageResponse>>> getTransportPackagesOwner(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = SecurityUtils.requireUserId(principal);
        Page<TransportPackageResponse> result = transportPackageService.getPackagesBySender(
                userId, PaginationUtils.sanitizePage(page), PaginationUtils.sanitizeSize(size)
        );
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.from(result)));
    }

    @GetMapping("/rental")
    public ResponseEntity<ApiResponse<PageResponse<TransportPackageResponse>>> getTransportPackagesRental(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = SecurityUtils.requireUserId(principal);
        Page<TransportPackageResponse> result = transportPackageService.getPackagesByReceiver(
                userId, PaginationUtils.sanitizePage(page), PaginationUtils.sanitizeSize(size)
        );
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.from(result)));
    }

    @PostMapping("/request-delivery")
    public ResponseEntity<ApiResponse<TransportPackageResponse>> requestDelivery(
            @RequestBody @Validated(OnCreate.class) TransportPackageRequest request,
            @AuthenticationPrincipal JwtPrincipal principal) {
        request.setSenderId(SecurityUtils.requireUserId(principal));
        TransportPackageResponse result = transportPackageService.requestDelivery(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Tạo yêu cầu vận chuyển thành công", result));
    }

    @PatchMapping("/{id}/cancel-delivery")
    public ResponseEntity<ApiResponse<Void>> cancelDeliveryRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        transportPackageService.cancelDeliveryRequest(id, SecurityUtils.requireUserId(principal));
        return ResponseEntity.ok(ApiResponse.ok("Hủy yêu cầu vận chuyển thành công", null));
    }
}
