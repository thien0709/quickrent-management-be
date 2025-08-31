package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.reponse.RentalRequestResponse;
import com.bxt.quickrent_management_be.dto.reponse.RentalTransactionResponse;
import com.bxt.quickrent_management_be.dto.reponse.TransactionImageResponse;
import com.bxt.quickrent_management_be.dto.request.RentalTransactionRequest;
import com.bxt.quickrent_management_be.dto.request.TransactionImageRequest;
import com.bxt.quickrent_management_be.entities.RentalTransaction;
import com.bxt.quickrent_management_be.entities.TransactionsImage;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.RentalTransactionService;
import com.bxt.quickrent_management_be.services.TransactionImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiRentalTransactionController {
    @Autowired
    private RentalTransactionService rentalTransactionService;
    @Autowired
    private TransactionImageService transactionImageService;

    @PostMapping("/rental-transactions")
    public ResponseEntity<?> createRentalTransaction(@ModelAttribute RentalTransactionRequest rentalTransactionRequest) {
        RentalTransactionResponse rentalTransaction = rentalTransactionService.createRentalTransaction(rentalTransactionRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(rentalTransaction);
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
    @GetMapping("/rental-transactions/code/{transactionCode}")
    public ResponseEntity<RentalTransactionResponse> getRentalTransactionByCode(@PathVariable String transactionCode) {
        RentalTransactionResponse rentalTransaction = rentalTransactionService.getRentalTransactionByCode(transactionCode);
        return ResponseEntity.ok(rentalTransaction);
    }

    @PostMapping ("/rental-transactions/{transactionId}/images")
    public ResponseEntity<?> uploadTransactionImages(
            @ModelAttribute TransactionImageRequest images,
            @PathVariable Long transactionId) {
        List<TransactionImageResponse> uploadedImages = transactionImageService.uploadImage(images, transactionId);
        return ResponseEntity.ok(uploadedImages);
    }

    @GetMapping("/rental-transactions/{transactionId}/images")
    public ResponseEntity<List<TransactionsImage>> getImagesByTransactionId(@PathVariable Long transactionId) {
        List<TransactionsImage> images = transactionImageService.getImageByTransactionId(transactionId);
        return ResponseEntity.ok(images);
    }

    @DeleteMapping("/rental-transactions/{transactionId}/images")
    public ResponseEntity<?> deleteImagesByTransactionId(@PathVariable Long transactionId) {
        transactionImageService.deleteImageByTransactionId(transactionId);
        return ResponseEntity.ok(Map.of("message", "Xóa hình ảnh giao dịch thành công"));
    }

    @GetMapping("/rental-transactions/by-request/{requestId}")
    public ResponseEntity<RentalTransactionResponse> getRentalTransactionByRequestId(@PathVariable Long requestId) {
        RentalTransactionResponse rentalTransaction = rentalTransactionService.getRentalTransactionByRequestId(requestId);
        return ResponseEntity.ok(rentalTransaction);
    }
    @PatchMapping("/rental-transactions/{id}/confirm-pickup")
    public ResponseEntity<RentalTransactionResponse> confirmPickup(
            @PathVariable Long id,
            @RequestParam String status,
            @AuthenticationPrincipal JwtPrincipal principal) {
        RentalTransactionResponse updated = rentalTransactionService.confirmPickupAndUpdateStatus(id, status, principal);
        return ResponseEntity.ok(updated);
    }
}
