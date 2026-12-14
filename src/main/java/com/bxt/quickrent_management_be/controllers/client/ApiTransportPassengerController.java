package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.common.utils.EnumUtils;
import com.bxt.quickrent_management_be.configs.AppConstants;
import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.response.TransportPassengerResponse;
import com.bxt.quickrent_management_be.dto.response.TransportServiceResponse;
import com.bxt.quickrent_management_be.dto.request.TransportPassengerRequest;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.TransportPassengerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/transport-passengers")
public class ApiTransportPassengerController {

    @Autowired
    private TransportPassengerService transportPassengerService;

    @PostMapping
    public ResponseEntity<TransportPassengerResponse> createTransportPassenger(@RequestBody TransportPassengerRequest transportPassenger) {
        TransportPassengerResponse createdTransportPassenger = transportPassengerService.createTransportPassenger(transportPassenger);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTransportPassenger);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TransportPassengerResponse> updateTransportPassenger(@PathVariable Long id, @RequestBody TransportPassengerRequest transportPassenger) {
        TransportPassengerResponse updatedTransportPassenger = transportPassengerService.updateTransportPassenger(id, transportPassenger);
        return ResponseEntity.ok(updatedTransportPassenger);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TransportServiceResponse> updateTransportPassengerStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        TransportStatus statusEnum = EnumUtils.parseOrThrow(TransportStatus.class, status, ErrorCode.INVALID_REQUEST);
        TransportServiceResponse updated = transportPassengerService.updateTransportPassengerStatus(id, statusEnum);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransportPassengerResponse> getTransportPassengerById(@PathVariable Long id) {
        TransportPassengerResponse transportPassenger = transportPassengerService.getTransportPassengerById(id);
        return ResponseEntity.ok(transportPassenger);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteTransportPassenger(@PathVariable Long id) {
        transportPassengerService.deleteTransportPassenger(id);
        return ResponseEntity.ok(Map.of("message", "Xóa TransportPassenger thành công"));
    }

    @GetMapping("/owner")
    public ResponseEntity<?> getTransportPassengersOwner(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page
    ) {
        return ResponseEntity.ok(transportPassengerService.getTransportPassengersOwner(principal.userId(), page,AppConstants.DEFAULT_PAGE_SIZE));
    }

    @GetMapping("/rental")
    public ResponseEntity<?> getTransportPassengersRental(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page) {
        return ResponseEntity.ok(transportPassengerService.getTransportPassengersRental(principal.userId(), page, AppConstants.DEFAULT_PAGE_SIZE));
    }
    // === BOOKING METHODS - THÊM VÀO CUỐI CLASS ===

    @PostMapping("/book")
    public ResponseEntity<TransportPassengerResponse> bookRide(
            @RequestBody TransportPassengerRequest request,
            @AuthenticationPrincipal JwtPrincipal principal) {
        request.setUserId(principal.userId());
        TransportPassengerResponse result = transportPassengerService.bookRide(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PostMapping("/{id}/cancel-booking")
    public ResponseEntity<Map<String, String>> cancelBooking(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        transportPassengerService.cancelBooking(id, principal.userId());
        return ResponseEntity.ok(Map.of("message", "Hủy booking thành công"));
    }
}