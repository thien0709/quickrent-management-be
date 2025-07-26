package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.reponse.RentalTransactionResponse;
import com.bxt.quickrent_management_be.dto.request.RentalTransactionRequest;

public interface RentalTransactionService {
    RentalTransactionResponse createRentalTransaction(RentalTransactionRequest rentalTransactionRequest);
    RentalTransactionResponse getRentalTransactionById(Long id);
    RentalTransactionResponse updateRentalTransaction(Long id, RentalTransactionRequest rentalTransactionRequest);
    RentalTransactionResponse updateRentalTransactionStatus(Long id, String status);
    void deleteRentalTransaction(Long id);
    String generateTransactionCode();
    RentalTransactionResponse getRentalTransactionByCode(String transactionCode);

}
