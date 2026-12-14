package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.configs.AppConstants;
import com.bxt.quickrent_management_be.dto.request.TransportPackageRequest;
import com.bxt.quickrent_management_be.dto.response.TransportPackageResponse;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.security.utils.SecurityUtils;
import com.bxt.quickrent_management_be.services.TransportPackageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transport-packages")
@RequiredArgsConstructor
public class ApiTransportPackageController {

    private final TransportPackageService transportPackageService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TransportPackageResponse>> getAllTransportPackages() {
        List<TransportPackageResponse> transportPackages = transportPackageService.getAllTransportPackages();
        return ResponseEntity.ok(transportPackages);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransportPackageResponse> getTransportPackageById(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        TransportPackageResponse transportPackage = transportPackageService.getTransportPackageById(id, principal);
        return ResponseEntity.ok(transportPackage);
    }

    @PostMapping
    public ResponseEntity<TransportPackageResponse> createTransportPackage(
            @RequestBody TransportPackageRequest transportPackageRequest,
            @AuthenticationPrincipal JwtPrincipal principal) {
        transportPackageRequest.setSenderId(SecurityUtils.requireUserId(principal));
        TransportPackageResponse createdTransportPackage = transportPackageService.requestDelivery(transportPackageRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTransportPackage);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TransportPackageResponse> updateTransportPackage(
            @PathVariable Long id,
            @RequestBody TransportPackageRequest transportPackageRequest,
            @AuthenticationPrincipal JwtPrincipal principal) {
        TransportPackageResponse updatedTransportPackage = transportPackageService.updateTransportPackage(id, transportPackageRequest, principal);
        return ResponseEntity.ok(updatedTransportPackage);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteTransportPackage(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        transportPackageService.deleteTransportPackage(id, principal);
        return ResponseEntity.ok(Map.of("message", "Xóa TransportPackage thành công"));
    }

    @GetMapping("/owner")
    public ResponseEntity<Page<TransportPackageResponse>> getTransportPackagesOwner(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page) {
        Long userId = SecurityUtils.requireUserId(principal);
        return ResponseEntity.ok(
                transportPackageService.getPackagesBySender(userId, page, AppConstants.DEFAULT_PAGE_SIZE)
        );
    }

    @GetMapping("/rental")
    public ResponseEntity<Page<TransportPackageResponse>> getTransportPackagesRental(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page) {
        Long userId = SecurityUtils.requireUserId(principal);
        return ResponseEntity.ok(
                transportPackageService.getPackagesByReceiver(userId, page, AppConstants.DEFAULT_PAGE_SIZE)
        );
    }

    @PostMapping("/request-delivery")
    public ResponseEntity<TransportPackageResponse> requestDelivery(
            @RequestBody TransportPackageRequest request,
            @AuthenticationPrincipal JwtPrincipal principal) {
        request.setSenderId(SecurityUtils.requireUserId(principal));
        TransportPackageResponse result = transportPackageService.requestDelivery(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PostMapping("/{id}/cancel-delivery")
    public ResponseEntity<Map<String, String>> cancelDeliveryRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        transportPackageService.cancelDeliveryRequest(id, SecurityUtils.requireUserId(principal));
        return ResponseEntity.ok(Map.of("message", "Hủy yêu cầu vận chuyển thành công"));
    }
}
