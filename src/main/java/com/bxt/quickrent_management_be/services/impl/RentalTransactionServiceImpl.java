package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.common.utils.EnumUtils;
import com.bxt.quickrent_management_be.dto.enums.NotificationType;
import com.bxt.quickrent_management_be.dto.enums.PaymentStatus;
import com.bxt.quickrent_management_be.dto.response.RentalTransactionResponse;
import com.bxt.quickrent_management_be.entities.RentalRequest;
import com.bxt.quickrent_management_be.entities.RentalTransaction;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.RentalTransactionMapper;
import com.bxt.quickrent_management_be.repositories.RentalRequestRepository;
import com.bxt.quickrent_management_be.repositories.RentalTransactionRepository;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.RentalTransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@Transactional
public class RentalTransactionServiceImpl implements RentalTransactionService {

    @Autowired private RentalTransactionRepository rentalTransactionRepository;
    @Autowired private RentalTransactionMapper rentalTransactionMapper;
    @Autowired private RentalRequestRepository rentalRequestRepository;
    @Autowired private NotificationPushService notificationPushService;

    @Override
    public RentalTransactionResponse getRentalTransactionById(Long id) {
        RentalTransaction rentalTransaction = rentalTransactionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "RentalTransaction not found with id: " + id));
        return rentalTransactionMapper.toResponse(rentalTransaction);
    }

    @Override
    public RentalTransactionResponse updatePaymentStatus(Long transactionId, PaymentStatus newStatus) {
        RentalTransaction existingTransaction = rentalTransactionRepository.findById(transactionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "RentalTransaction not found with id: " + transactionId));

        existingTransaction.setPaymentStatus(newStatus);
        existingTransaction.setUpdatedAt(Instant.now());
        RentalTransaction saved = rentalTransactionRepository.save(existingTransaction);

        notifyPaymentUpdate(saved, newStatus);
        return rentalTransactionMapper.toResponse(saved);
    }

    @Override
    public void deleteRentalTransaction(Long id) {
        RentalTransaction rentalTransaction = rentalTransactionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Không tìm thấy RentalTransaction với id: " + id));
        rentalTransactionRepository.delete(rentalTransaction);
    }

    @Override
    public String generateTransactionCode() {
        String code;
        do {
            code = "TX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (rentalTransactionRepository.existsByTransactionCode(code));
        return code;
    }

    @Override
    public RentalTransactionResponse getRentalTransactionByCode(String transactionCode) {
        return rentalTransactionRepository.findByTransactionCode(transactionCode)
                .map(rentalTransactionMapper::toResponse)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "RentalTransaction not found with code: " + transactionCode));
    }

    @Override
    public RentalTransactionResponse getRentalTransactionByRequestId(Long requestId) {
        RentalRequest rentalRequest = rentalRequestRepository.findById(requestId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "RentalRequest not found with id: " + requestId));

        return rentalTransactionRepository.findByRentalRequest(rentalRequest)
                .map(rentalTransactionMapper::toResponse)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Transaction not found for request id: " + requestId));
    }

    @Override
    public RentalTransactionResponse confirmPickupAndUpdateStatus(Long transactionId, String newStatus, JwtPrincipal principal) {
        RentalTransaction transaction = rentalTransactionRepository.findById(transactionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Giao dịch không tồn tại: " + transactionId));

        Long currentUserId = principal.userId();
        Long renterId = transaction.getRentalRequest().getRenter().getId();
        Long ownerId  = transaction.getRentalRequest().getItem().getOwner().getId();

        if (!currentUserId.equals(renterId) && !currentUserId.equals(ownerId)) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Bạn không có quyền xác nhận giao dịch này.");
        }

        PaymentStatus statusEnum = EnumUtils.parseOrThrow(PaymentStatus.class, newStatus, ErrorCode.INVALID_REQUEST);

        if (currentUserId.equals(ownerId) && statusEnum != PaymentStatus.PAID) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Chủ cho thuê chỉ được xác nhận thanh toán thành công (PAID).");
        }
        if (currentUserId.equals(renterId) && statusEnum == PaymentStatus.PAID) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Người thuê không được xác nhận thanh toán.");
        }

        transaction.setPaymentStatus(statusEnum);
        transaction.setUpdatedAt(Instant.now());
        RentalTransaction saved = rentalTransactionRepository.save(transaction);

        notifyPaymentUpdate(saved, statusEnum);
        return rentalTransactionMapper.toResponse(saved);
    }

    private void notifyPaymentUpdate(RentalTransaction tx, PaymentStatus status) {
        Long renterId = tx.getRentalRequest().getRenter().getId();
        Long ownerId  = tx.getRentalRequest().getItem().getOwner().getId();
        String code   = tx.getTransactionCode() != null ? tx.getTransactionCode() : String.valueOf(tx.getId());

        notificationPushService.notifyUser(
                renterId,
                NotificationType.PAYMENT,
                "Cập nhật thanh toán",
                "Thanh toán cho giao dịch " + code + " hiện là: " + status,
                "TRANSACTION",
                tx.getId()
        );
        notificationPushService.notifyUser(
                ownerId,
                NotificationType.PAYMENT,
                "Cập nhật thanh toán",
                "Trạng thái thanh toán giao dịch " + code + " hiện là: " + status,
                "TRANSACTION",
                tx.getId()
        );
    }
}
