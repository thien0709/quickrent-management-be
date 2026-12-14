package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.common.utils.EnumUtils;
import com.bxt.quickrent_management_be.dto.enums.NotificationType;
import com.bxt.quickrent_management_be.dto.enums.RentalStatus;
import com.bxt.quickrent_management_be.dto.enums.TransactionImageType;
import com.bxt.quickrent_management_be.dto.response.TransactionImageResponse;
import com.bxt.quickrent_management_be.dto.request.TransactionImageRequest;
import com.bxt.quickrent_management_be.entities.RentalRequest;
import com.bxt.quickrent_management_be.entities.RentalTransaction;
import com.bxt.quickrent_management_be.entities.TransactionsImage;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.TransactionImageMapper;
import com.bxt.quickrent_management_be.repositories.RentalRequestRepository;
import com.bxt.quickrent_management_be.repositories.RentalTransactionRepository;
import com.bxt.quickrent_management_be.repositories.TransactionImageRepository;
import com.bxt.quickrent_management_be.services.CloudinaryService;
import com.bxt.quickrent_management_be.services.TransactionImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class TransactionImageServiceImpl implements TransactionImageService {

    @Autowired private TransactionImageRepository transactionImageRepository;
    @Autowired private RentalTransactionRepository rentalTransactionRepository;
    @Autowired private CloudinaryService cloudinaryService;
    @Autowired private TransactionImageMapper transactionImageMapper;
    @Autowired private RentalRequestRepository rentalRequestRepository;
    @Autowired private NotificationPushService notificationPushService;

    private static final int MAX_IMAGES_PER_TYPE = 3;

    @Override
    public List<TransactionImageResponse> uploadImage(TransactionImageRequest request, Long transactionId) {
        RentalTransaction rentalTransaction = rentalTransactionRepository.findById(transactionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Transaction not found with id: " + transactionId));

        if (request.getImages() == null || request.getImages().isEmpty()) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "No images provided for upload.");
        }
        TransactionImageType imageType = EnumUtils.parseOrThrow(
                TransactionImageType.class, request.getImageType(), ErrorCode.INVALID_REQUEST);

        long existingImagesCount = transactionImageRepository.countByTransactionAndImageType(rentalTransaction, imageType);
        if (existingImagesCount + request.getImages().size() > MAX_IMAGES_PER_TYPE) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Bạn chỉ có thể tải lên tối đa " + MAX_IMAGES_PER_TYPE + " ảnh cho mỗi loại (bàn giao/trả hàng).");
        }

        List<TransactionsImage> savedImages = new ArrayList<>();
        for (MultipartFile file : request.getImages()) {
            if (file != null && !file.isEmpty()) {
                String imageUrl = cloudinaryService.uploadFile(file);
                TransactionsImage transactionsImage = new TransactionsImage();
                transactionsImage.setTransaction(rentalTransaction);
                transactionsImage.setImageType(imageType);
                transactionsImage.setImageUrl(imageUrl);
                savedImages.add(transactionImageRepository.save(transactionsImage));
            }
        }

        RentalRequest rr = rentalTransaction.getRentalRequest();
        RentalStatus changedTo = updateRentalRequestStatusAfterUpload(rr, imageType);
        if (changedTo == RentalStatus.READY_FOR_PICKUP) {
            Long renterId = rr.getRenter().getId();
            notificationPushService.notifyUser(
                    renterId,
                    NotificationType.RENTAL_UPDATE,
                    "Sẵn sàng bàn giao",
                    "Ảnh bàn giao đã được tải lên. Bạn có thể đến nhận hàng.",
                    "TRANSACTION",
                    rentalTransaction.getId()
            );
        } else if (changedTo == RentalStatus.RETURNED) {
            Long ownerId = rr.getItem().getOwner().getId();
            notificationPushService.notifyUser(
                    ownerId,
                    NotificationType.RENTAL_UPDATE,
                    "Người thuê đã trả hàng",
                    "Ảnh trả hàng đã được tải lên. Vui lòng kiểm tra để hoàn tất.",
                    "TRANSACTION",
                    rentalTransaction.getId()
            );
        }

        return transactionImageMapper.toResponseList(savedImages);
    }

    private RentalStatus updateRentalRequestStatusAfterUpload(RentalRequest request, TransactionImageType imageType) {
        if (imageType == TransactionImageType.PICKUP && request.getStatus() == RentalStatus.CONFIRMED) {
            request.setStatus(RentalStatus.READY_FOR_PICKUP);
            rentalRequestRepository.save(request);
            return RentalStatus.READY_FOR_PICKUP;
        } else if (imageType == TransactionImageType.RETURN && request.getStatus() == RentalStatus.RENTING) {
            request.setStatus(RentalStatus.RETURNED);
            rentalRequestRepository.save(request);
            return RentalStatus.RETURNED;
        }
        return null;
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
