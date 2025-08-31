package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.reponse.RentalTransactionResponse;
import com.bxt.quickrent_management_be.dto.request.RentalTransactionRequest;
import com.bxt.quickrent_management_be.security.JwtPrincipal;

public interface RentalTransactionService {
    RentalTransactionResponse createRentalTransaction(RentalTransactionRequest rentalTransactionRequest);
    RentalTransactionResponse getRentalTransactionById(Long id);
    RentalTransactionResponse updateRentalTransaction(Long id, RentalTransactionRequest rentalTransactionRequest);
    RentalTransactionResponse updateRentalTransactionStatus(Long id, String status);
    void deleteRentalTransaction(Long id);
    String generateTransactionCode();
    RentalTransactionResponse getRentalTransactionByCode(String transactionCode);
    RentalTransactionResponse getRentalTransactionByRequestId(Long requestId);
    RentalTransactionResponse confirmPickupAndUpdateStatus(Long transactionId, String newStatus, JwtPrincipal principal);

}
