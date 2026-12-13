package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.enums.PaymentStatus;
import com.bxt.quickrent_management_be.dto.response.RentalTransactionResponse;
import com.bxt.quickrent_management_be.security.JwtPrincipal;

public interface RentalTransactionService {
    RentalTransactionResponse getRentalTransactionById(Long id);
    RentalTransactionResponse updatePaymentStatus(Long transactionId, PaymentStatus newStatus);
    void deleteRentalTransaction(Long id);
    String generateTransactionCode();
    RentalTransactionResponse getRentalTransactionByCode(String transactionCode);
    RentalTransactionResponse getRentalTransactionByRequestId(Long requestId);
    RentalTransactionResponse confirmPickupAndUpdateStatus(Long transactionId, String newStatus, JwtPrincipal principal);
}