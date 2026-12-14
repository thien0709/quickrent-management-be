package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.request.TransportServiceRequest;
import com.bxt.quickrent_management_be.dto.response.TransportPackageResponse;
import com.bxt.quickrent_management_be.dto.response.TransportPassengerResponse;
import com.bxt.quickrent_management_be.dto.response.TransportServiceResponse;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.security.utils.SecurityUtils;
import com.bxt.quickrent_management_be.services.TransportServiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transport-services")
@RequiredArgsConstructor
public class ApiTransportServiceController {

    private final TransportServiceService transportServiceService;

    @GetMapping("/{id}")
    public ResponseEntity<TransportServiceResponse> getTransportServiceById(@PathVariable Long id) {
        TransportServiceResponse transportService = transportServiceService.getTransportServiceById(id);
        return ResponseEntity.ok(transportService);
    }

    @GetMapping
    public ResponseEntity<List<TransportServiceResponse>> getAllTransportServices() {
        return ResponseEntity.ok(transportServiceService.getAllTransportServices());
    }

    @PostMapping
    public ResponseEntity<TransportServiceResponse> createTransportService(
            @RequestBody TransportServiceRequest transportService,
            @AuthenticationPrincipal JwtPrincipal principal) {
        TransportServiceResponse created = transportServiceService.createTransportService(transportService, principal);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TransportServiceResponse> updateTransportService(
            @PathVariable Long id,
            @RequestBody TransportServiceRequest transportService,
            @AuthenticationPrincipal JwtPrincipal principal) {
        TransportServiceResponse updated = transportServiceService.updateTransportService(id, transportService, principal);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteTransportService(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        transportServiceService.deleteTransportService(id, principal);
        return ResponseEntity.ok(Map.of("message", "Xóa TransportService thành công"));
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<TransportServiceResponse> confirmTrip(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        Long driverId = SecurityUtils.requireUserId(principal);
        TransportServiceResponse result = transportServiceService.confirmTrip(id, driverId);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<TransportServiceResponse> startTrip(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        Long driverId = SecurityUtils.requireUserId(principal);
        TransportServiceResponse result = transportServiceService.startTrip(id, driverId);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<TransportServiceResponse> completeTrip(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        Long driverId = SecurityUtils.requireUserId(principal);
        TransportServiceResponse result = transportServiceService.completeTrip(id, driverId);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<TransportServiceResponse> cancelTrip(
            @PathVariable Long id,
            @RequestParam(required = false) String reason,
            @AuthenticationPrincipal JwtPrincipal principal) {
        Long driverId = SecurityUtils.requireUserId(principal);
        TransportServiceResponse result = transportServiceService.cancelTrip(id, driverId, reason);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}/bookings-info")
    public ResponseEntity<Map<String, Object>> getBookingsInfo(@PathVariable Long id) {
        boolean hasBookings = transportServiceService.hasAnyBookings(id);
        return ResponseEntity.ok(Map.of(
                "hasBookings", hasBookings,
                "canConfirm", hasBookings
        ));
    }

    @GetMapping("/{id}/packages")
    public ResponseEntity<List<TransportPackageResponse>> getPackagesByService(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        return ResponseEntity.ok(transportServiceService.getPackagesByServiceId(id, principal));
    }

    @GetMapping("/{id}/passengers")
    public ResponseEntity<List<TransportPassengerResponse>> getPassengersByService(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        return ResponseEntity.ok(transportServiceService.getPassengersByServiceId(id, principal));
    }
}
