package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.configs.AppConstants;
import com.bxt.quickrent_management_be.dto.request.TransportPassengerRequest;
import com.bxt.quickrent_management_be.dto.response.TransportPassengerResponse;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.security.utils.SecurityUtils;
import com.bxt.quickrent_management_be.services.TransportPassengerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/transport-passengers")
@RequiredArgsConstructor
public class ApiTransportPassengerController {

    private final TransportPassengerService transportPassengerService;

    @PostMapping
    public ResponseEntity<TransportPassengerResponse> createTransportPassenger(
            @RequestBody TransportPassengerRequest transportPassenger,
            @AuthenticationPrincipal JwtPrincipal principal) {
        transportPassenger.setUserId(SecurityUtils.requireUserId(principal));
        TransportPassengerResponse createdTransportPassenger = transportPassengerService.bookRide(transportPassenger);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTransportPassenger);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TransportPassengerResponse> updateTransportPassenger(
            @PathVariable Long id,
            @RequestBody TransportPassengerRequest transportPassenger,
            @AuthenticationPrincipal JwtPrincipal principal) {
        TransportPassengerResponse updatedTransportPassenger = transportPassengerService.updateTransportPassenger(id, transportPassenger, principal);
        return ResponseEntity.ok(updatedTransportPassenger);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransportPassengerResponse> getTransportPassengerById(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        TransportPassengerResponse transportPassenger = transportPassengerService.getTransportPassengerById(id, principal);
        return ResponseEntity.ok(transportPassenger);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteTransportPassenger(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        transportPassengerService.deleteTransportPassenger(id, principal);
        return ResponseEntity.ok(Map.of("message", "Xóa TransportPassenger thành công"));
    }

    @GetMapping("/owner")
    public ResponseEntity<Page<TransportPassengerResponse>> getTransportPassengersOwner(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page) {
        Long userId = SecurityUtils.requireUserId(principal);
        return ResponseEntity.ok(
                transportPassengerService.getTransportPassengersOwner(userId, page, AppConstants.DEFAULT_PAGE_SIZE)
        );
    }

    @GetMapping("/rental")
    public ResponseEntity<Page<TransportPassengerResponse>> getTransportPassengersRental(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page) {
        Long userId = SecurityUtils.requireUserId(principal);
        return ResponseEntity.ok(
                transportPassengerService.getTransportPassengersRental(userId, page, AppConstants.DEFAULT_PAGE_SIZE)
        );
    }

    @PostMapping("/book")
    public ResponseEntity<TransportPassengerResponse> bookRide(
            @RequestBody TransportPassengerRequest request,
            @AuthenticationPrincipal JwtPrincipal principal) {
        request.setUserId(SecurityUtils.requireUserId(principal));
        TransportPassengerResponse result = transportPassengerService.bookRide(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PostMapping("/{id}/cancel-booking")
    public ResponseEntity<Map<String, String>> cancelBooking(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        transportPassengerService.cancelBooking(id, SecurityUtils.requireUserId(principal));
        return ResponseEntity.ok(Map.of("message", "Hủy booking thành công"));
    }
}
