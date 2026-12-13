package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.response.TransactionImageResponse;
import com.bxt.quickrent_management_be.dto.request.TransactionImageRequest;
import com.bxt.quickrent_management_be.entities.TransactionsImage;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface TransactionImageService {
    List<TransactionImageResponse> uploadImage(TransactionImageRequest images , Long transactionId);
    List<TransactionsImage> getImageByTransactionId(Long transactionId);
    void deleteImageByTransactionId(Long transactionId);

}
