package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.common.utils.EnumUtils;
import com.bxt.quickrent_management_be.configs.AppConstants;
import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.response.TransportPackageResponse;
import com.bxt.quickrent_management_be.dto.response.TransportPassengerResponse;
import com.bxt.quickrent_management_be.dto.response.TransportServiceResponse;
import com.bxt.quickrent_management_be.dto.request.TransportServiceRequest;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.TransportServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transport-services") // Gom chung mapping cho gọn
public class ApiTransportServiceController {
    @Autowired
    private TransportServiceService transportServiceService;

    @GetMapping("/{id}")
    public ResponseEntity<TransportServiceResponse> getTransportServiceById(@PathVariable Long id) {
        TransportServiceResponse transportService = transportServiceService.getTransportServiceById(id);
        return ResponseEntity.ok(transportService);
    }

    @GetMapping
    public ResponseEntity<?> getAllTransportServices() {
        return ResponseEntity.ok(transportServiceService.getAllTransportServices());
    }

    @PostMapping
    public ResponseEntity<TransportServiceResponse> createTransportService(@RequestBody TransportServiceRequest transportService) {
        TransportServiceResponse created = transportServiceService.createTransportService(transportService);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    @PostMapping("/{id}/status")
    public ResponseEntity<TransportServiceResponse> updateTransportServiceStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        TransportStatus statusEnum = EnumUtils.parseOrThrow(TransportStatus.class, status, ErrorCode.INVALID_REQUEST);
        TransportServiceResponse updated = transportServiceService.updateTransportServiceStatus(id, statusEnum);

        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TransportServiceResponse> updateTransportService(
            @PathVariable Long id,
            @RequestBody TransportServiceRequest transportService) {
        TransportServiceResponse updated = transportServiceService.updateTransportService(id, transportService);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTransportService(@PathVariable Long id) {
        transportServiceService.deleteTransportService(id);
        return ResponseEntity.ok(Map.of("message", "Xóa TransportService thành công"));
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<TransportServiceResponse> confirmTrip(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        TransportServiceResponse result = transportServiceService.confirmTrip(id, principal.userId());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<TransportServiceResponse> startTrip(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        TransportServiceResponse result = transportServiceService.startTrip(id, principal.userId());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<TransportServiceResponse> completeTrip(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        TransportServiceResponse result = transportServiceService.completeTrip(id, principal.userId());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<TransportServiceResponse> cancelTrip(
            @PathVariable Long id,
            @RequestParam(required = false) String reason,
            @AuthenticationPrincipal JwtPrincipal principal) {
        TransportServiceResponse result = transportServiceService.cancelTrip(id, principal.userId(), reason);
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
    public ResponseEntity<List<TransportPackageResponse>> getPackagesByService(@PathVariable Long id) {
        return ResponseEntity.ok(transportServiceService.getPackagesByServiceId(id));
    }

    @GetMapping("/{id}/passengers")
    public ResponseEntity<List<TransportPassengerResponse>> getPassengersByService(@PathVariable Long id) {
        return ResponseEntity.ok(transportServiceService.getPassengersByServiceId(id));
    }


}