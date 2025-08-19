package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.reponse.RentalRequestResponse;
import com.bxt.quickrent_management_be.dto.request.RentalRequestRequest;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.RentalRequestService;
import org.springframework.beans.factory.annotation.Autowired;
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
    public ResponseEntity<?> getRentalRequestByUser(@AuthenticationPrincipal JwtPrincipal principal) {
        return ResponseEntity.ok(this.rentalRequestService.getRentalRequestByUser(principal.userId()));
    }

    @GetMapping("/rental-requests/renter")
    public ResponseEntity<?> getRentalRequestByRenterUser(@AuthenticationPrincipal JwtPrincipal principal) {
        return ResponseEntity.ok(this.rentalRequestService.getRentalRequestByRenterUser(principal.userId()));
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
