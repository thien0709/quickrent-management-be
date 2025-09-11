package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.enums.TransactionImageType;
import com.bxt.quickrent_management_be.dto.reponse.TransactionImageResponse;
import com.bxt.quickrent_management_be.dto.request.TransactionImageRequest;
import com.bxt.quickrent_management_be.entities.RentalTransaction;
import com.bxt.quickrent_management_be.entities.TransactionsImage;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.TransactionImageMapper;
import com.bxt.quickrent_management_be.repositories.RentalTransactionRepository;
import com.bxt.quickrent_management_be.repositories.TransactionImageRepository;
import com.bxt.quickrent_management_be.services.CloudinaryService;
import com.bxt.quickrent_management_be.services.TransactionImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class TransactionImageServiceImpl implements TransactionImageService {

    @Autowired
    private TransactionImageRepository transactionImageRepository;
    @Autowired
    private RentalTransactionRepository rentalTransactionRepository;
    @Autowired
    private CloudinaryService cloudinaryService;
    @Autowired
    private TransactionImageMapper transactionImageMapper;

    @Override
    public List<TransactionImageResponse> uploadImage(TransactionImageRequest request, Long transactionId) {
        RentalTransaction rentalTransaction = rentalTransactionRepository.findById(transactionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Transaction not found with id: " + transactionId));

        if (request.getImages() == null || request.getImages().isEmpty()) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "No images provided for upload.");
        }
        if (!StringUtils.hasText(request.getImageType())) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Image type must be provided.");
        }
        TransactionImageType imageType = TransactionImageType.valueOf(request.getImageType().toUpperCase());

        List<TransactionsImage> imageList = new ArrayList<>();

        for (MultipartFile file : request.getImages()) {
            if (file != null && !file.isEmpty()) {
                String imageUrl = cloudinaryService.uploadFile(file);

                TransactionsImage transactionsImage = new TransactionsImage();
                transactionsImage.setTransaction(rentalTransaction);
                // SỬA LỖI Ở ĐÂY: Gán bằng Enum
                transactionsImage.setImageType(imageType);
                transactionsImage.setImageUrl(imageUrl);

                transactionImageRepository.save(transactionsImage);
                imageList.add(transactionsImage);
            }
        }

        return transactionImageMapper.toResponseList(imageList);
    }


    @Override
    public List<TransactionsImage> getImageByTransactionId(Long transactionId) {
        RentalTransaction rentalTransaction = rentalTransactionRepository.findById(transactionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Transaction not found with id: " + transactionId));
        return transactionImageRepository.findByTransaction(rentalTransaction);
    }

    @Override
    public void deleteImageByTransactionId(Long transactionId) {
        RentalTransaction rentalTransaction = rentalTransactionRepository.findById(transactionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Transaction not found with id: " + transactionId));

        List<TransactionsImage> images = transactionImageRepository.findByTransaction(rentalTransaction);
        if (!images.isEmpty()) {
            transactionImageRepository.deleteAll(images);
        }
    }
}