package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.reponse.RentalRequestResponse;
import com.bxt.quickrent_management_be.dto.request.RentalRequestRequest;
import com.bxt.quickrent_management_be.services.RentalRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiRentalRequestController {

    @Autowired
    private RentalRequestService rentalRequestService;

    @PostMapping("/rental-requests")
    public ResponseEntity<?> createRentalRequest(@ModelAttribute RentalRequestRequest rentalRequest) {
        System.out.println("Creating RentalRequest with data: " +
                "itemId=" + rentalRequest.getItemId() +
                ", renterId=" + rentalRequest.getRenterId() +
                ", rentalStartTime=" + rentalRequest.getRentalStartTime() +
                ", rentalEndTime=" + rentalRequest.getRentalEndTime() +
                ", totalPrice=" + rentalRequest.getTotalPrice() +
                ", chatRoomId=" + rentalRequest.getChatRoomId());
        this.rentalRequestService.createRentalRequest(rentalRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Đăng ký thành công"));
    }
    @PostMapping("/rental-requests/{id}")
    public ResponseEntity<?> updateRentalRequest(
            @ModelAttribute RentalRequestRequest rentalRequest,
            @PathVariable Long id) {

        RentalRequestResponse updated = this.rentalRequestService.updateRentalRequest(id, rentalRequest);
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
