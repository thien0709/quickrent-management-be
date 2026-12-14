package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.request.ConfirmPaymentRequest;
import com.bxt.quickrent_management_be.dto.request.SettleDepositRequest;
import com.bxt.quickrent_management_be.dto.request.TransactionImageRequest;
import com.bxt.quickrent_management_be.dto.response.RentalTransactionResponse;
import com.bxt.quickrent_management_be.dto.response.TransactionImageResponse;
import com.bxt.quickrent_management_be.entities.TransactionsImage;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.RentalTransactionService;
import com.bxt.quickrent_management_be.services.TransactionImageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rental-transactions")
@RequiredArgsConstructor
public class ApiRentalTransactionController {

    private final RentalTransactionService rentalTransactionService;
    private final TransactionImageService transactionImageService;

    @GetMapping("/{id}")
    public ResponseEntity<RentalTransactionResponse> getRentalTransactionById(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        RentalTransactionResponse rentalTransaction = rentalTransactionService.getRentalTransactionById(id, principal);
        return ResponseEntity.ok(rentalTransaction);
    }

    @GetMapping("/by-request/{requestId}")
    public ResponseEntity<RentalTransactionResponse> getRentalTransactionByRequestId(
            @PathVariable Long requestId,
            @AuthenticationPrincipal JwtPrincipal principal) {
        RentalTransactionResponse rentalTransaction = rentalTransactionService.getRentalTransactionByRequestId(requestId, principal);
        return ResponseEntity.ok(rentalTransaction);
    }

    @PatchMapping("/{id}/confirm-payment")
    public ResponseEntity<RentalTransactionResponse> confirmPayment(
            @PathVariable Long id,
            @RequestBody(required = false) ConfirmPaymentRequest request,
            @AuthenticationPrincipal JwtPrincipal principal) {
        String status = request != null ? request.getStatus() : null;
        RentalTransactionResponse updated = rentalTransactionService.confirmPickupAndUpdateStatus(id, status, principal);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/settle-deposit")
    public ResponseEntity<RentalTransactionResponse> settleDeposit(
            @PathVariable Long id,
            @RequestBody @Valid SettleDepositRequest request,
            @AuthenticationPrincipal JwtPrincipal principal) {
        RentalTransactionResponse updated = rentalTransactionService.settleDeposit(id, request, principal);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{transactionId}/images")
    public ResponseEntity<List<TransactionImageResponse>> uploadTransactionImages(
            @ModelAttribute TransactionImageRequest images,
            @PathVariable Long transactionId,
            @AuthenticationPrincipal JwtPrincipal principal) {
        List<TransactionImageResponse> uploadedImages = transactionImageService.uploadImage(images, transactionId, principal);
        return ResponseEntity.ok(uploadedImages);
    }

    @GetMapping("/{transactionId}/images")
    public ResponseEntity<List<TransactionsImage>> getImagesByTransactionId(
            @PathVariable Long transactionId,
            @AuthenticationPrincipal JwtPrincipal principal) {
        List<TransactionsImage> images = transactionImageService.getImageByTransactionId(transactionId, principal);
        return ResponseEntity.ok(images);
    }

    @DeleteMapping("/{transactionId}/images")
    public ResponseEntity<Map<String, String>> deleteImagesByTransactionId(
            @PathVariable Long transactionId,
            @AuthenticationPrincipal JwtPrincipal principal) {
        transactionImageService.deleteImageByTransactionId(transactionId, principal);
        return ResponseEntity.ok(Map.of("message", "Xóa hình ảnh giao dịch thành công"));
    }
}
