package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.configs.AppConstants;
import com.bxt.quickrent_management_be.dto.reponse.RentalRequestResponse;
import com.bxt.quickrent_management_be.dto.request.RentalRequestRequest;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.RentalRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiRentalRequestController {

    @Autowired
    private RentalRequestService rentalRequestService;

    @PostMapping("/rental-requests")
    public ResponseEntity<?> createRentalRequest(@RequestBody RentalRequestRequest rentalRequest,
                                                 @AuthenticationPrincipal JwtPrincipal principal) {
        RentalRequestResponse rental = this.rentalRequestService.createRentalRequest(rentalRequest, principal.userId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(rental);
    }

    @GetMapping("/rental-requests/owner")
    public ResponseEntity<Page<RentalRequestResponse>> getRentalRequestByUser(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page) {

        Page<RentalRequestResponse> result = rentalRequestService.getRentalRequestByUser(
                principal.userId(), page, AppConstants.DEFAULT_PAGE_SIZE
        );
        return ResponseEntity.ok(result);
    }

    @GetMapping("/rental-requests/renter")
    public ResponseEntity<Page<RentalRequestResponse>> getRentalRequestByRenterUser(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page) {

        Page<RentalRequestResponse> result = rentalRequestService.getRentalRequestByRenterUser(
                principal.userId(), page, AppConstants.DEFAULT_PAGE_SIZE
        );
        return ResponseEntity.ok(result);
    }
    @PatchMapping("/rental-requests/{id}")
    public ResponseEntity<?> updateRentalRequest(
            @ModelAttribute RentalRequestRequest rentalRequest,
            @PathVariable Long id) {

        RentalRequestResponse updated = this.rentalRequestService.updateRentalRequest(id, rentalRequest);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/rental-requests/{id}/status")
    public ResponseEntity<RentalRequestResponse> updateRentalRequestStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @AuthenticationPrincipal JwtPrincipal principal) {
        RentalRequestResponse updated = this.rentalRequestService.updateRentalRequestStatus(id, status, principal);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/rental-requests/{id}")
    public ResponseEntity<RentalRequestResponse> getRentalRequestById(@PathVariable Long id) {
        RentalRequestResponse rentalRequest = this.rentalRequestService.getRentalRequestById(id);
        return ResponseEntity.ok(rentalRequest);
    }

    @DeleteMapping("/rental-requests/{id}")
    public ResponseEntity<Map<String, String>> deleteRentalRequest(@PathVariable Long id) {
        this.rentalRequestService.deleteRentalRequest(id);
        return ResponseEntity.ok(Map.of("message", "Xóa RentalRequest thành công"));
    }

}
