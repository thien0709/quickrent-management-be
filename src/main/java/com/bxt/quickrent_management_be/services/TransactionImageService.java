package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.request.TransactionImageRequest;
import com.bxt.quickrent_management_be.dto.response.TransactionImageResponse;
import com.bxt.quickrent_management_be.entities.TransactionsImage;
import com.bxt.quickrent_management_be.security.JwtPrincipal;

import java.util.List;

public interface TransactionImageService {
    List<TransactionImageResponse> uploadImage(TransactionImageRequest images, Long transactionId);
    List<TransactionImageResponse> uploadImage(TransactionImageRequest images, Long transactionId, JwtPrincipal principal);
    List<TransactionsImage> getImageByTransactionId(Long transactionId);
    List<TransactionsImage> getImageByTransactionId(Long transactionId, JwtPrincipal principal);
    List<TransactionImageResponse> getImageResponsesByTransactionId(Long transactionId, JwtPrincipal principal);
    void deleteImageByTransactionId(Long transactionId);
    void deleteImageByTransactionId(Long transactionId, JwtPrincipal principal);
}
