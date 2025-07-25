package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.reponse.RentalRequestResponse;
import com.bxt.quickrent_management_be.dto.reponse.RentalTransactionResponse;
import com.bxt.quickrent_management_be.dto.request.RentalTransactionRequest;
import com.bxt.quickrent_management_be.entities.RentalTransaction;
import com.bxt.quickrent_management_be.services.RentalTransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiRentalTransactionController {
    @Autowired
    private RentalTransactionService rentalTransactionService;

    @PostMapping("/rental-transactions")
    public ResponseEntity<?> createRentalTransaction(@ModelAttribute RentalTransactionRequest rentalTransactionRequest) {
        RentalTransactionResponse rentalTransaction = rentalTransactionService.createRentalTransaction(rentalTransactionRequest);
        return ResponseEntity.ok(rentalTransaction);
    }
    @PatchMapping("/rental-transactions/{id}")
    public ResponseEntity<?> updateRentalTransaction(@PathVariable Long id, @ModelAttribute RentalTransactionRequest rentalTransactionRequest) {
        RentalTransactionResponse updatedTransaction = rentalTransactionService.updateRentalTransaction(id, rentalTransactionRequest);
        return ResponseEntity.ok(updatedTransaction);
    }

    @PatchMapping("/rental-transactions/{id}/status")
    public ResponseEntity<RentalTransactionResponse> updateRentalTransactionStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        RentalTransactionResponse updated = rentalTransactionService.updateRentalTransactionStatus(id, status);
        return ResponseEntity.ok(updated);
    }
    @GetMapping("/rental-transactions/{id}")
    public ResponseEntity<RentalTransactionResponse> getRentalTransactionById(@PathVariable Long id) {
        RentalTransactionResponse rentalTransaction = rentalTransactionService.getRentalTransactionById(id);
        return ResponseEntity.ok(rentalTransaction);
    }
    @DeleteMapping("/rental-transactions/{id}")
    public ResponseEntity<?> deleteRentalTransaction(@PathVariable Long id) {
        rentalTransactionService.deleteRentalTransaction(id);
        return ResponseEntity.ok(Map.of("message", "Xóa RentalTransaction thành công"));
    }

}
