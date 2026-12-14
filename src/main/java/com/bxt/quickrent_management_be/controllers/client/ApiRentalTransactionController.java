package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.common.dto.ApiResponse;
import com.bxt.quickrent_management_be.common.validation.OnCreate;
import com.bxt.quickrent_management_be.dto.request.ConfirmPaymentRequest;
import com.bxt.quickrent_management_be.dto.request.SettleDepositRequest;
import com.bxt.quickrent_management_be.dto.request.TransactionImageRequest;
import com.bxt.quickrent_management_be.dto.response.RentalTransactionResponse;
import com.bxt.quickrent_management_be.dto.response.TransactionImageResponse;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.RentalTransactionService;
import com.bxt.quickrent_management_be.services.TransactionImageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rental-transactions")
@RequiredArgsConstructor
public class ApiRentalTransactionController {

    private final RentalTransactionService rentalTransactionService;
    private final TransactionImageService transactionImageService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RentalTransactionResponse>> getRentalTransactionById(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        RentalTransactionResponse rentalTransaction = rentalTransactionService.getRentalTransactionById(id, principal);
        return ResponseEntity.ok(ApiResponse.ok(rentalTransaction));
    }

    @GetMapping("/by-request/{requestId}")
    public ResponseEntity<ApiResponse<RentalTransactionResponse>> getRentalTransactionByRequestId(
            @PathVariable Long requestId,
            @AuthenticationPrincipal JwtPrincipal principal) {
        RentalTransactionResponse rentalTransaction = rentalTransactionService.getRentalTransactionByRequestId(requestId, principal);
        return ResponseEntity.ok(ApiResponse.ok(rentalTransaction));
    }

    @PatchMapping("/{id}/confirm-payment")
    public ResponseEntity<ApiResponse<RentalTransactionResponse>> confirmPayment(
            @PathVariable Long id,
            @RequestBody(required = false) ConfirmPaymentRequest request,
            @AuthenticationPrincipal JwtPrincipal principal) {
        String status = request != null ? request.getStatus() : null;
        RentalTransactionResponse updated = rentalTransactionService.confirmPickupAndUpdateStatus(id, status, principal);
        return ResponseEntity.ok(ApiResponse.ok("Cập nhật trạng thái thanh toán thành công", updated));
    }

    @PatchMapping("/{id}/settle-deposit")
    public ResponseEntity<ApiResponse<RentalTransactionResponse>> settleDeposit(
            @PathVariable Long id,
            @RequestBody @Valid SettleDepositRequest request,
            @AuthenticationPrincipal JwtPrincipal principal) {
        RentalTransactionResponse updated = rentalTransactionService.settleDeposit(id, request, principal);
        return ResponseEntity.ok(ApiResponse.ok("Xử lý tiền cọc thành công", updated));
    }

    @PostMapping("/{transactionId}/images")
    public ResponseEntity<ApiResponse<List<TransactionImageResponse>>> uploadTransactionImages(
            @ModelAttribute @Validated(OnCreate.class) TransactionImageRequest images,
            @PathVariable Long transactionId,
            @AuthenticationPrincipal JwtPrincipal principal) {
        List<TransactionImageResponse> uploadedImages = transactionImageService.uploadImage(images, transactionId, principal);
        return ResponseEntity.ok(ApiResponse.ok("Tải ảnh giao dịch thành công", uploadedImages));
    }

    @GetMapping("/{transactionId}/images")
    public ResponseEntity<ApiResponse<List<TransactionImageResponse>>> getImagesByTransactionId(
            @PathVariable Long transactionId,
            @AuthenticationPrincipal JwtPrincipal principal) {
        List<TransactionImageResponse> images = transactionImageService.getImageResponsesByTransactionId(transactionId, principal);
        return ResponseEntity.ok(ApiResponse.ok(images));
    }

    @DeleteMapping("/{transactionId}/images")
    public ResponseEntity<ApiResponse<Void>> deleteImagesByTransactionId(
            @PathVariable Long transactionId,
            @AuthenticationPrincipal JwtPrincipal principal) {
        transactionImageService.deleteImageByTransactionId(transactionId, principal);
        return ResponseEntity.ok(ApiResponse.ok("Xóa hình ảnh giao dịch thành công", null));
    }
}
