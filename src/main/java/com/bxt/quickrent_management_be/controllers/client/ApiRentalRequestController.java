package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.configs.AppConstants;
import com.bxt.quickrent_management_be.dto.response.RentalRequestResponse;
import com.bxt.quickrent_management_be.dto.request.RentalRequestRequest;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.RentalRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rental-requests")
public class ApiRentalRequestController {

    @Autowired
    private RentalRequestService rentalRequestService;

    @PostMapping
    public ResponseEntity<RentalRequestResponse> createRentalRequest(@RequestBody RentalRequestRequest rentalRequest,
                                                                     @AuthenticationPrincipal JwtPrincipal principal) {
        RentalRequestResponse rental = this.rentalRequestService.createRentalRequest(rentalRequest, principal.userId());
        return ResponseEntity.status(HttpStatus.CREATED).body(rental);
    }

    @GetMapping("/owner")
    public ResponseEntity<Page<RentalRequestResponse>> getRentalRequestByOwner(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page) {

        Page<RentalRequestResponse> result = rentalRequestService.getRentalRequestByUser(
                principal.userId(), page,  AppConstants.DEFAULT_PAGE_SIZE
        );
        return ResponseEntity.ok(result);
    }

    @GetMapping("/renter")
    public ResponseEntity<Page<RentalRequestResponse>> getRentalRequestByRenter(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page) {

        Page<RentalRequestResponse> result = rentalRequestService.getRentalRequestByRenterUser(
                principal.userId(), page,  AppConstants.DEFAULT_PAGE_SIZE
        );
        return ResponseEntity.ok(result);
    }


    @GetMapping("/renter/on-confirm")
    public ResponseEntity<List<RentalRequestResponse>> getRentalRequestByRenterOnConfirm(
            @AuthenticationPrincipal JwtPrincipal principal) {
        List<RentalRequestResponse> result = rentalRequestService.getConfirmedRentalRequestsByRenter(principal.userId());

        return ResponseEntity.ok(result);
    }
    @GetMapping("/{id}")
    public ResponseEntity<RentalRequestResponse> getRentalRequestById(@PathVariable Long id) {
        RentalRequestResponse rentalRequest = this.rentalRequestService.getRentalRequestById(id);
        return ResponseEntity.ok(rentalRequest);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<RentalRequestResponse> updateRentalRequest(
            @RequestBody RentalRequestRequest rentalRequest,
            @PathVariable Long id) {
        RentalRequestResponse updated = this.rentalRequestService.updateRentalRequest(id, rentalRequest);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/start")
    public ResponseEntity<RentalRequestResponse> startRental(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        RentalRequestResponse updated = rentalRequestService.startRental(id, principal);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/confirm")
    public ResponseEntity<RentalRequestResponse> confirmRentalRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        RentalRequestResponse updated = rentalRequestService.confirmRentalRequest(id, principal);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<RentalRequestResponse> rejectRentalRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        RentalRequestResponse updated = rentalRequestService.rejectRentalRequest(id, principal);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<RentalRequestResponse> cancelRentalRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        RentalRequestResponse updated = rentalRequestService.cancelRentalRequest(id, principal);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<RentalRequestResponse> completeRentalRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        RentalRequestResponse updated = rentalRequestService.completeRentalRequest(id, principal);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteRentalRequest(@PathVariable Long id) {
        this.rentalRequestService.deleteRentalRequest(id);
        return ResponseEntity.ok(Map.of("message", "Xóa RentalRequest thành công"));
    }
}