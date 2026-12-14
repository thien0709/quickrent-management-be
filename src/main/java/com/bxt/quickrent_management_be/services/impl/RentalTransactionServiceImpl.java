package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.common.utils.EnumUtils;
import com.bxt.quickrent_management_be.dto.enums.DepositStatus;
import com.bxt.quickrent_management_be.dto.enums.NotificationType;
import com.bxt.quickrent_management_be.dto.enums.PaymentStatus;
import com.bxt.quickrent_management_be.dto.enums.RentalStatus;
import com.bxt.quickrent_management_be.dto.request.SettleDepositRequest;
import com.bxt.quickrent_management_be.dto.response.RentalTransactionResponse;
import com.bxt.quickrent_management_be.entities.RentalRequest;
import com.bxt.quickrent_management_be.entities.RentalTransaction;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.RentalTransactionMapper;
import com.bxt.quickrent_management_be.repositories.RentalRequestRepository;
import com.bxt.quickrent_management_be.repositories.RentalTransactionRepository;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.security.utils.SecurityUtils;
import com.bxt.quickrent_management_be.services.NotificationPushService;
import com.bxt.quickrent_management_be.services.RentalTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RentalTransactionServiceImpl implements RentalTransactionService {

    private static final Set<RentalStatus> DEPOSIT_SETTLABLE_STATUSES = EnumSet.of(
            RentalStatus.RETURNED,
            RentalStatus.COMPLETED,
            RentalStatus.CANCELLED
    );

    private static final Set<RentalStatus> PAYMENT_BLOCKED_REQUEST_STATUSES = EnumSet.of(
            RentalStatus.PENDING,
            RentalStatus.REJECTED,
            RentalStatus.CANCELLED
    );

    private final RentalTransactionRepository rentalTransactionRepository;
    private final RentalTransactionMapper rentalTransactionMapper;
    private final RentalRequestRepository rentalRequestRepository;
    private final NotificationPushService notificationPushService;

    @Override
    public RentalTransactionResponse getRentalTransactionById(Long id) {
        return rentalTransactionMapper.toResponse(findTransactionById(id));
    }

    @Override
    public RentalTransactionResponse getRentalTransactionById(Long id, JwtPrincipal principal) {
        RentalTransaction tx = findTransactionById(id);
        assertTransactionParticipantOrAdmin(tx, principal, "Bạn không có quyền xem giao dịch này.");
        return rentalTransactionMapper.toResponse(tx);
    }

    @Override
    @Transactional
    public RentalTransactionResponse updatePaymentStatus(Long transactionId, PaymentStatus newStatus) {
        RentalTransaction existingTransaction = findTransactionById(transactionId);

        existingTransaction.setPaymentStatus(newStatus);
        existingTransaction.setUpdatedAt(Instant.now());
        RentalTransaction saved = rentalTransactionRepository.save(existingTransaction);

        notifyPaymentUpdate(saved, newStatus);
        return rentalTransactionMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteRentalTransaction(Long id) {
        RentalTransaction rentalTransaction = findTransactionById(id);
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
                .orElseThrow(() -> new BusinessException(ErrorCode.TRANSACTION_NOT_FOUND, "RentalTransaction not found with code: " + transactionCode));
    }

    @Override
    public RentalTransactionResponse getRentalTransactionByRequestId(Long requestId) {
        RentalRequest rentalRequest = rentalRequestRepository.findById(requestId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RENTAL_REQUEST_NOT_FOUND, "RentalRequest not found with id: " + requestId));

        return rentalTransactionRepository.findByRentalRequest(rentalRequest)
                .map(rentalTransactionMapper::toResponse)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRANSACTION_NOT_FOUND, "Transaction not found for request id: " + requestId));
    }

    @Override
    public RentalTransactionResponse getRentalTransactionByRequestId(Long requestId, JwtPrincipal principal) {
        RentalRequest rentalRequest = rentalRequestRepository.findById(requestId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RENTAL_REQUEST_NOT_FOUND, "RentalRequest not found with id: " + requestId));

        RentalTransaction tx = rentalTransactionRepository.findByRentalRequest(rentalRequest)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRANSACTION_NOT_FOUND, "Transaction not found for request id: " + requestId));

        assertTransactionParticipantOrAdmin(tx, principal, "Bạn không có quyền xem giao dịch này.");
        return rentalTransactionMapper.toResponse(tx);
    }

    @Override
    @Transactional
    public RentalTransactionResponse confirmPickupAndUpdateStatus(Long transactionId, String newStatus, JwtPrincipal principal) {
        RentalTransaction transaction = findTransactionById(transactionId);
        Long currentUserId = SecurityUtils.requireUserId(principal);
        boolean isAdmin = SecurityUtils.isAdmin(principal);
        Long renterId = transaction.getRentalRequest().getRenter().getId();
        Long ownerId = transaction.getRentalRequest().getItem().getOwner().getId();

        if (!isAdmin && !currentUserId.equals(renterId) && !currentUserId.equals(ownerId)) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Bạn không có quyền xác nhận giao dịch này.");
        }

        if (PAYMENT_BLOCKED_REQUEST_STATUSES.contains(transaction.getRentalRequest().getStatus())) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Không thể cập nhật thanh toán cho đơn thuê ở trạng thái hiện tại.");
        }

        PaymentStatus statusEnum = (newStatus == null || newStatus.isBlank())
                ? PaymentStatus.PAID
                : EnumUtils.parseOrThrow(PaymentStatus.class, newStatus, ErrorCode.INVALID_REQUEST);

        PaymentStatus currentStatus = transaction.getPaymentStatus();
        if (currentStatus == PaymentStatus.REFUNDED) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Giao dịch đã được hoàn tiền, không thể thay đổi trạng thái.");
        }
        if (currentStatus == PaymentStatus.PAID && (statusEnum == PaymentStatus.PENDING || statusEnum == PaymentStatus.FAILED)) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Không thể chuyển giao dịch đã thanh toán về trạng thái chưa thanh toán.");
        }

        if (!isAdmin) {
            if (currentUserId.equals(ownerId) && statusEnum != PaymentStatus.PAID) {
                throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Chủ cho thuê chỉ được xác nhận thanh toán thành công (PAID).");
            }
            if (currentUserId.equals(renterId) && (statusEnum == PaymentStatus.PAID || statusEnum == PaymentStatus.REFUNDED)) {
                throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Người thuê không được tự xác nhận thanh toán hoặc hoàn tiền.");
            }
        }

        transaction.setPaymentStatus(statusEnum);
        transaction.setUpdatedAt(Instant.now());
        RentalTransaction saved = rentalTransactionRepository.save(transaction);

        notifyPaymentUpdate(saved, statusEnum);
        return rentalTransactionMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public RentalTransactionResponse settleDeposit(Long transactionId, SettleDepositRequest request, JwtPrincipal principal) {
        RentalTransaction transaction = findTransactionById(transactionId);
        Long ownerId = transaction.getRentalRequest().getItem().getOwner().getId();
        SecurityUtils.assertOwnerOrAdmin(principal, ownerId, "Chỉ chủ cho thuê hoặc quản trị viên mới có quyền xử lý tiền cọc.");

        if (!DEPOSIT_SETTLABLE_STATUSES.contains(transaction.getRentalRequest().getStatus())) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Chỉ có thể xử lý tiền cọc khi đơn thuê đã trả hàng, hoàn tất hoặc bị hủy.");
        }

        if (transaction.getDepositStatus() != DepositStatus.HELD) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Tiền cọc không ở trạng thái đang giữ (HELD) để xử lý.");
        }

        DepositStatus targetStatus = EnumUtils.parseOrThrow(
                DepositStatus.class, request.getDepositStatus(), ErrorCode.INVALID_REQUEST);

        if (targetStatus != DepositStatus.REFUNDED
                && targetStatus != DepositStatus.PARTIALLY_REFUNDED
                && targetStatus != DepositStatus.FORFEITED) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Trạng thái xử lý cọc phải là REFUNDED, PARTIALLY_REFUNDED hoặc FORFEITED.");
        }

        BigDecimal depositAmount = transaction.getDepositAmount() != null ? transaction.getDepositAmount() : BigDecimal.ZERO;
        BigDecimal penaltyAmount = request.getPenaltyAmount() != null ? request.getPenaltyAmount() : BigDecimal.ZERO;

        if (penaltyAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Số tiền phạt không được âm.");
        }

        if (targetStatus == DepositStatus.REFUNDED && penaltyAmount.compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Hoàn toàn bộ cọc (REFUNDED) thì tiền phạt phải bằng 0.");
        }
        if (targetStatus == DepositStatus.PARTIALLY_REFUNDED) {
            if (penaltyAmount.compareTo(BigDecimal.ZERO) <= 0 || penaltyAmount.compareTo(depositAmount) >= 0) {
                throw new BusinessException(ErrorCode.INVALID_REQUEST, "Hoàn cọc một phần yêu cầu tiền phạt lớn hơn 0 và nhỏ hơn tiền cọc.");
            }
        }
        if (targetStatus == DepositStatus.FORFEITED) {
            if (penaltyAmount.compareTo(BigDecimal.ZERO) == 0) {
                penaltyAmount = depositAmount;
            } else if (penaltyAmount.compareTo(depositAmount) > 0) {
                throw new BusinessException(ErrorCode.INVALID_REQUEST, "Tiền phạt khấu trừ cọc không được vượt quá tiền cọc.");
            }
        }

        transaction.setDepositStatus(targetStatus);
        transaction.setPenaltyAmount(penaltyAmount);
        transaction.setUpdatedAt(Instant.now());
        RentalTransaction saved = rentalTransactionRepository.save(transaction);

        notifyDepositUpdate(saved);
        return rentalTransactionMapper.toResponse(saved);
    }

    private RentalTransaction findTransactionById(Long id) {
        return rentalTransactionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRANSACTION_NOT_FOUND, "Không tìm thấy RentalTransaction với id: " + id));
    }

    private void assertTransactionParticipantOrAdmin(RentalTransaction tx, JwtPrincipal principal, String message) {
        Long renterId = tx.getRentalRequest().getRenter().getId();
        Long ownerId = tx.getRentalRequest().getItem().getOwner().getId();
        SecurityUtils.assertParticipantOrAdmin(principal, message, renterId, ownerId);
    }

    private void notifyPaymentUpdate(RentalTransaction tx, PaymentStatus status) {
        Long renterId = tx.getRentalRequest().getRenter().getId();
        Long ownerId = tx.getRentalRequest().getItem().getOwner().getId();
        String code = tx.getTransactionCode() != null ? tx.getTransactionCode() : String.valueOf(tx.getId());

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

    private void notifyDepositUpdate(RentalTransaction tx) {
        Long renterId = tx.getRentalRequest().getRenter().getId();
        Long ownerId = tx.getRentalRequest().getItem().getOwner().getId();
        String code = tx.getTransactionCode() != null ? tx.getTransactionCode() : String.valueOf(tx.getId());
        String msg = "Trạng thái tiền cọc giao dịch " + code + ": " + tx.getDepositStatus();

        notificationPushService.notifyUser(renterId, NotificationType.PAYMENT, "Cập nhật tiền cọc", msg, "TRANSACTION", tx.getId());
        notificationPushService.notifyUser(ownerId, NotificationType.PAYMENT, "Cập nhật tiền cọc", msg, "TRANSACTION", tx.getId());
    }
}
