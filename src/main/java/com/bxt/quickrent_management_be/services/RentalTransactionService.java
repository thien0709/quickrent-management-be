package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.enums.PaymentStatus;
import com.bxt.quickrent_management_be.dto.request.SettleDepositRequest;
import com.bxt.quickrent_management_be.dto.response.RentalTransactionResponse;
import com.bxt.quickrent_management_be.security.JwtPrincipal;

public interface RentalTransactionService {
    RentalTransactionResponse getRentalTransactionById(Long id);
    RentalTransactionResponse getRentalTransactionById(Long id, JwtPrincipal principal);
    RentalTransactionResponse updatePaymentStatus(Long transactionId, PaymentStatus newStatus);
    void deleteRentalTransaction(Long id);
    String generateTransactionCode();
    RentalTransactionResponse getRentalTransactionByCode(String transactionCode);
    RentalTransactionResponse getRentalTransactionByRequestId(Long requestId);
    RentalTransactionResponse getRentalTransactionByRequestId(Long requestId, JwtPrincipal principal);
    RentalTransactionResponse confirmPickupAndUpdateStatus(Long transactionId, String newStatus, JwtPrincipal principal);
    RentalTransactionResponse settleDeposit(Long transactionId, SettleDepositRequest request, JwtPrincipal principal);
}
