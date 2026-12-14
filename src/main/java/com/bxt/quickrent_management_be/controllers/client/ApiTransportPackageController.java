package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.common.utils.EnumUtils;
import com.bxt.quickrent_management_be.configs.AppConstants;
import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.response.TransportPackageResponse;
import com.bxt.quickrent_management_be.dto.response.TransportServiceResponse;
import com.bxt.quickrent_management_be.dto.request.TransportPackageRequest;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.TransportPackageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transport-packages")
public class ApiTransportPackageController {
    @Autowired
    private TransportPackageService transportPackageService;

    @GetMapping
    public ResponseEntity<List<TransportPackageResponse>> getAllTransportPackages() {
        List<TransportPackageResponse> transportPackages = transportPackageService.getAllTransportPackages();
        return ResponseEntity.ok(transportPackages);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransportPackageResponse> getTransportPackageById(@PathVariable Long id) {
        TransportPackageResponse transportPackage = transportPackageService.getTransportPackageById(id);
        return ResponseEntity.ok(transportPackage);
    }

    @PostMapping
    public ResponseEntity<TransportPackageResponse> createTransportPackage(@RequestBody TransportPackageRequest transportPackageRequest) {
        TransportPackageResponse createdTransportPackage = transportPackageService.createTransportPackage(transportPackageRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTransportPackage);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TransportPackageResponse> updateTransportPackage(@PathVariable Long id, @RequestBody TransportPackageRequest transportPackageRequest) {
        TransportPackageResponse updatedTransportPackage = transportPackageService.updateTransportPackage(id, transportPackageRequest);
        return ResponseEntity.ok(updatedTransportPackage);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TransportServiceResponse> updateTransportPackageStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        TransportStatus statusEnum = EnumUtils.parseOrThrow(TransportStatus.class, status, ErrorCode.INVALID_REQUEST);
        TransportServiceResponse updated = transportPackageService.updateTransportPackageStatus(id, statusEnum);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteTransportPackage(@PathVariable Long id) {
        transportPackageService.deleteTransportPackage(id);
        return ResponseEntity.ok(Map.of("message", "Xóa TransportPackage thành công"));
    }


    @GetMapping("/owner")
    public ResponseEntity<Page<TransportPackageResponse>> getTransportPackagesOwner(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page) {
        return ResponseEntity.ok(
                transportPackageService.getPackagesBySender(principal.userId(), page, AppConstants.DEFAULT_PAGE_SIZE)
        );
    }

    @GetMapping("/rental")
    public ResponseEntity<Page<TransportPackageResponse>> getTransportPackagesRental(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page) {
        return ResponseEntity.ok(
                transportPackageService.getPackagesByReceiver(principal.userId(), page, AppConstants.DEFAULT_PAGE_SIZE)
        );
    }


    @PostMapping("/request-delivery")
    public ResponseEntity<TransportPackageResponse> requestDelivery(
            @RequestBody TransportPackageRequest request,
            @AuthenticationPrincipal JwtPrincipal principal) {
        request.setSenderId(principal.userId());
        TransportPackageResponse result = transportPackageService.requestDelivery(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PostMapping("/{id}/cancel-delivery")
    public ResponseEntity<Map<String, String>> cancelDeliveryRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        transportPackageService.cancelDeliveryRequest(id, principal.userId());
        return ResponseEntity.ok(Map.of("message", "Hủy yêu cầu vận chuyển thành công"));
    }
}