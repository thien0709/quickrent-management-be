package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.common.utils.EnumUtils;
import com.bxt.quickrent_management_be.dto.enums.NotificationType;
import com.bxt.quickrent_management_be.dto.enums.RentalStatus;
import com.bxt.quickrent_management_be.dto.enums.TransactionImageType;
import com.bxt.quickrent_management_be.dto.request.TransactionImageRequest;
import com.bxt.quickrent_management_be.dto.response.TransactionImageResponse;
import com.bxt.quickrent_management_be.entities.RentalRequest;
import com.bxt.quickrent_management_be.entities.RentalTransaction;
import com.bxt.quickrent_management_be.entities.TransactionsImage;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.TransactionImageMapper;
import com.bxt.quickrent_management_be.repositories.RentalRequestRepository;
import com.bxt.quickrent_management_be.repositories.RentalTransactionRepository;
import com.bxt.quickrent_management_be.repositories.TransactionImageRepository;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.security.utils.SecurityUtils;
import com.bxt.quickrent_management_be.services.CloudinaryService;
import com.bxt.quickrent_management_be.services.NotificationPushService;
import com.bxt.quickrent_management_be.services.TransactionImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class TransactionImageServiceImpl implements TransactionImageService {

    private static final int MAX_IMAGES_PER_TYPE = 3;

    private final TransactionImageRepository transactionImageRepository;
    private final RentalTransactionRepository rentalTransactionRepository;
    private final CloudinaryService cloudinaryService;
    private final TransactionImageMapper transactionImageMapper;
    private final RentalRequestRepository rentalRequestRepository;
    private final NotificationPushService notificationPushService;

    @Override
    @Transactional
    public List<TransactionImageResponse> uploadImage(TransactionImageRequest request, Long transactionId) {
        return uploadImageInternal(request, transactionId, null);
    }

    @Override
    @Transactional
    public List<TransactionImageResponse> uploadImage(TransactionImageRequest request, Long transactionId, JwtPrincipal principal) {
        SecurityUtils.requireUserId(principal);
        return uploadImageInternal(request, transactionId, principal);
    }

    private List<TransactionImageResponse> uploadImageInternal(TransactionImageRequest request, Long transactionId, JwtPrincipal principal) {
        RentalTransaction rentalTransaction = findTransactionById(transactionId);
        RentalRequest rr = rentalTransaction.getRentalRequest();

        if (request == null || request.getImages() == null || request.getImages().isEmpty()) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "No images provided for upload.");
        }

        TransactionImageType imageType = EnumUtils.parseOrThrow(
                TransactionImageType.class, request.getImageType(), ErrorCode.INVALID_REQUEST);

        if (principal != null) {
            Long ownerId = rr.getItem().getOwner().getId();
            Long renterId = rr.getRenter().getId();
            if (imageType == TransactionImageType.PICKUP) {
                SecurityUtils.assertOwnerOrAdmin(principal, ownerId, "Chỉ chủ cho thuê mới được tải ảnh bàn giao (PICKUP).");
                if (rr.getStatus() != RentalStatus.CONFIRMED && rr.getStatus() != RentalStatus.READY_FOR_PICKUP) {
                    throw new BusinessException(ErrorCode.INVALID_REQUEST, "Chỉ có thể tải ảnh bàn giao khi đơn thuê ở trạng thái CONFIRMED hoặc READY_FOR_PICKUP.");
                }
            } else if (imageType == TransactionImageType.RETURN) {
                SecurityUtils.assertOwnerOrAdmin(principal, renterId, "Chỉ người thuê mới được tải ảnh trả hàng (RETURN).");
                if (rr.getStatus() != RentalStatus.RENTING && rr.getStatus() != RentalStatus.RETURNED) {
                    throw new BusinessException(ErrorCode.INVALID_REQUEST, "Chỉ có thể tải ảnh trả hàng khi đơn thuê ở trạng thái RENTING hoặc RETURNED.");
                }
            }
        }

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

        RentalStatus changedTo = updateRentalRequestStatusAfterUpload(rr, imageType);
        if (changedTo == RentalStatus.READY_FOR_PICKUP) {
            notificationPushService.notifyUser(
                    rr.getRenter().getId(),
                    NotificationType.RENTAL_UPDATE,
                    "Sẵn sàng bàn giao",
                    "Ảnh bàn giao đã được tải lên. Bạn có thể đến nhận hàng.",
                    "TRANSACTION",
                    rentalTransaction.getId()
            );
        } else if (changedTo == RentalStatus.RETURNED) {
            notificationPushService.notifyUser(
                    rr.getItem().getOwner().getId(),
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
        RentalTransaction rentalTransaction = findTransactionById(transactionId);
        return transactionImageRepository.findByTransaction(rentalTransaction);
    }

    @Override
    public List<TransactionsImage> getImageByTransactionId(Long transactionId, JwtPrincipal principal) {
        RentalTransaction rentalTransaction = findTransactionById(transactionId);
        assertParticipantOrAdmin(rentalTransaction, principal, "Bạn không có quyền xem ảnh của giao dịch này.");
        return transactionImageRepository.findByTransaction(rentalTransaction);
    }

    @Override
    public List<TransactionImageResponse> getImageResponsesByTransactionId(Long transactionId, JwtPrincipal principal) {
        return transactionImageMapper.toResponseList(getImageByTransactionId(transactionId, principal));
    }

    @Override
    @Transactional
    public void deleteImageByTransactionId(Long transactionId) {
        RentalTransaction rentalTransaction = findTransactionById(transactionId);
        List<TransactionsImage> images = transactionImageRepository.findByTransaction(rentalTransaction);
        if (!images.isEmpty()) {
            transactionImageRepository.deleteAll(images);
        }
    }

    @Override
    @Transactional
    public void deleteImageByTransactionId(Long transactionId, JwtPrincipal principal) {
        RentalTransaction rentalTransaction = findTransactionById(transactionId);
        assertParticipantOrAdmin(rentalTransaction, principal, "Bạn không có quyền xóa ảnh của giao dịch này.");
        List<TransactionsImage> images = transactionImageRepository.findByTransaction(rentalTransaction);
        if (!images.isEmpty()) {
            transactionImageRepository.deleteAll(images);
        }
    }

    private RentalTransaction findTransactionById(Long transactionId) {
        return rentalTransactionRepository.findById(transactionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRANSACTION_NOT_FOUND, "Transaction not found with id: " + transactionId));
    }

    private void assertParticipantOrAdmin(RentalTransaction tx, JwtPrincipal principal, String message) {
        Long renterId = tx.getRentalRequest().getRenter().getId();
        Long ownerId = tx.getRentalRequest().getItem().getOwner().getId();
        SecurityUtils.assertParticipantOrAdmin(principal, message, renterId, ownerId);
    }
}
