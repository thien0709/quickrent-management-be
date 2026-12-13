package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.response.RentalTransactionResponse;
import com.bxt.quickrent_management_be.dto.response.TransactionImageResponse;
import com.bxt.quickrent_management_be.dto.request.TransactionImageRequest;
import com.bxt.quickrent_management_be.entities.TransactionsImage;
import com.bxt.quickrent_management_be.services.RentalTransactionService;
import com.bxt.quickrent_management_be.services.TransactionImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rental-transactions")
public class ApiRentalTransactionController {
    @Autowired
    private RentalTransactionService rentalTransactionService;
    @Autowired
    private TransactionImageService transactionImageService;

      @GetMapping("/{id}")
    public ResponseEntity<RentalTransactionResponse> getRentalTransactionById(@PathVariable Long id) {
        RentalTransactionResponse rentalTransaction = rentalTransactionService.getRentalTransactionById(id);
        return ResponseEntity.ok(rentalTransaction);
    }

    @GetMapping("/by-request/{requestId}")
    public ResponseEntity<RentalTransactionResponse> getRentalTransactionByRequestId(@PathVariable Long requestId) {
        RentalTransactionResponse rentalTransaction = rentalTransactionService.getRentalTransactionByRequestId(requestId);
        return ResponseEntity.ok(rentalTransaction);
    }

    @PostMapping("/{transactionId}/images")
    public ResponseEntity<List<TransactionImageResponse>> uploadTransactionImages(
            @ModelAttribute TransactionImageRequest images,
            @PathVariable Long transactionId) {
        List<TransactionImageResponse> uploadedImages = transactionImageService.uploadImage(images, transactionId);
        return ResponseEntity.ok(uploadedImages);
    }

    @GetMapping("/{transactionId}/images")
    public ResponseEntity<List<TransactionsImage>> getImagesByTransactionId(@PathVariable Long transactionId) {
        List<TransactionsImage> images = transactionImageService.getImageByTransactionId(transactionId);
        return ResponseEntity.ok(images);
    }

    @DeleteMapping("/{transactionId}/images")
    public ResponseEntity<Map<String, String>> deleteImagesByTransactionId(@PathVariable Long transactionId) {
        transactionImageService.deleteImageByTransactionId(transactionId);
        return ResponseEntity.ok(Map.of("message", "Xóa hình ảnh giao dịch thành công"));
    }
}