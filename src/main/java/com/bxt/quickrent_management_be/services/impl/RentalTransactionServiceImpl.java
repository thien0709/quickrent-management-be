package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.reponse.ItemResponse;
import com.bxt.quickrent_management_be.dto.reponse.RentalTransactionResponse;
import com.bxt.quickrent_management_be.dto.request.RentalTransactionRequest;
import com.bxt.quickrent_management_be.entities.RentalRequest;
import com.bxt.quickrent_management_be.entities.RentalTransaction;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.RentalTransactionMapper;
import com.bxt.quickrent_management_be.repositories.RentalRequestRepository;
import com.bxt.quickrent_management_be.repositories.RentalTransactionRepository;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.ItemService;
import com.bxt.quickrent_management_be.services.RentalTransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@Transactional
public class RentalTransactionServiceImpl implements RentalTransactionService {

    @Autowired
    private RentalTransactionRepository rentalTransactionRepository;

    @Autowired
    private RentalTransactionMapper rentalTransactionMapper;

    @Autowired
    private ItemService itemService;

    @Autowired
    private RentalRequestRepository rentalRequestRepository;

    @Override
    public RentalTransactionResponse createRentalTransaction(RentalTransactionRequest rentalTransactionRequest) {
        RentalTransaction rentalTransaction = rentalTransactionMapper.toEntity(rentalTransactionRequest);
        RentalRequest rentalRequest = rentalRequestRepository.findById(rentalTransactionRequest.getRentalRequestId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "RentalRequest not found with id: " + rentalTransactionRequest.getRentalRequestId()));
        ItemResponse item = itemService.getItemById(rentalRequest.getItem().getId());

        rentalTransaction.setCreatedAt(Instant.now());
        rentalTransaction.setTransactionCode(generateTransactionCode());
        rentalTransaction.setRentalRequest(rentalRequest);
        rentalTransaction.setAmount(rentalRequest.getTotalPrice());
        rentalTransaction.setDepositAmount(item.getDepositAmount());

        rentalTransaction = rentalTransactionRepository.save(rentalTransaction);
        return rentalTransactionMapper.toResponse(rentalTransaction);
    }

    @Override
    public RentalTransactionResponse getRentalTransactionById(Long id) {
        RentalTransaction rentalTransaction = rentalTransactionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND , "RentalTransaction not found with id: " + id));
        return rentalTransactionMapper.toResponse(rentalTransaction);
    }

    @Override
    public RentalTransactionResponse updateRentalTransaction(Long id, RentalTransactionRequest rentalTransactionRequest) {
        RentalTransaction existingTransaction = rentalTransactionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "RentalTransaction not found with id: " + id));
        rentalTransactionMapper.updateRentalTransactionFromDto( existingTransaction, rentalTransactionRequest);

        RentalTransaction saved  = rentalTransactionRepository.save(existingTransaction);
        return rentalTransactionMapper.toResponse(saved);
    }

    @Override
    public RentalTransactionResponse updateRentalTransactionStatus(Long id, String status) {
        RentalTransaction existingTransaction = rentalTransactionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "RentalTransaction not found with id: " + id));

        existingTransaction.setPaymentStatus(status);
        RentalTransaction saved = rentalTransactionRepository.save(existingTransaction);
        return rentalTransactionMapper.toResponse(saved);
    }

    @Override
    public void deleteRentalTransaction(Long id) {
        RentalTransaction rentalTransaction = rentalTransactionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND,"Không tìm thấy RentalTransaction với id: " + id));

        rentalTransactionRepository.delete(rentalTransaction);
    }

    @Override
    public RentalTransactionResponse getRentalTransactionByCode(String transactionCode) {
        return rentalTransactionRepository.findByTransactionCode(transactionCode)
                .map(rentalTransactionMapper::toResponse)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "RentalTransaction not found with code: " + transactionCode));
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
        Long ownerId = transaction.getRentalRequest().getItem().getOwner().getId();

        if (!currentUserId.equals(renterId) && !currentUserId.equals(ownerId)) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Bạn không có quyền xác nhận giao dịch này.");
        }

        if (currentUserId.equals(ownerId) && !"PAID".equalsIgnoreCase(newStatus)) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Chủ cho thuê chỉ được xác nhận thanh toán thành công.");
        }

        if (currentUserId.equals(renterId) && "PAID".equalsIgnoreCase(newStatus)) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Người thuê không được xác nhận thanh toán.");
        }

        transaction.setPaymentStatus(newStatus.toUpperCase());
        RentalTransaction saved = rentalTransactionRepository.save(transaction);
        return rentalTransactionMapper.toResponse(saved);
    }

}
