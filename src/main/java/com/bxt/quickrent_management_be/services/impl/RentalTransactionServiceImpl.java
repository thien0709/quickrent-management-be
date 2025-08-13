package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.reponse.ItemResponse;
import com.bxt.quickrent_management_be.dto.reponse.RentalRequestResponse;
import com.bxt.quickrent_management_be.dto.reponse.RentalTransactionResponse;
import com.bxt.quickrent_management_be.dto.request.RentalTransactionRequest;
import com.bxt.quickrent_management_be.entities.Item;
import com.bxt.quickrent_management_be.entities.RentalRequest;
import com.bxt.quickrent_management_be.entities.RentalTransaction;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.RentalRequestMapper;
import com.bxt.quickrent_management_be.mappers.RentalTransactionMapper;
import com.bxt.quickrent_management_be.repositories.RentalRequestRepository;
import com.bxt.quickrent_management_be.repositories.RentalTransactionRepository;
import com.bxt.quickrent_management_be.services.ItemService;
import com.bxt.quickrent_management_be.services.RentalRequestService;
import com.bxt.quickrent_management_be.services.RentalTransactionService;
import jakarta.persistence.EntityNotFoundException;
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
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "RentalRequest not found with id: " + rentalTransactionRequest.getRentalRequestId()));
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
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND , "RentalTransaction not found with id: " + id));
        return rentalTransactionMapper.toResponse(rentalTransaction);
    }

    @Override
    public RentalTransactionResponse updateRentalTransaction(Long id, RentalTransactionRequest rentalTransactionRequest) {
        RentalTransaction existingTransaction = rentalTransactionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "RentalTransaction not found with id: " + id));
        rentalTransactionMapper.updateRentalTransactionFromDto( existingTransaction, rentalTransactionRequest);

        RentalTransaction saved  = rentalTransactionRepository.save(existingTransaction);
        return rentalTransactionMapper.toResponse(saved);
    }

    @Override
    public RentalTransactionResponse updateRentalTransactionStatus(Long id, String status) {
        RentalTransaction existingTransaction = rentalTransactionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "RentalTransaction not found with id: " + id));

        existingTransaction.setPaymentStatus(status);
        RentalTransaction saved = rentalTransactionRepository.save(existingTransaction);
        return rentalTransactionMapper.toResponse(saved);
    }

    @Override
    public void deleteRentalTransaction(Long id) {
        RentalTransaction rentalTransaction = rentalTransactionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND,"Không tìm thấy RentalTransaction với id: " + id));

        rentalTransactionRepository.delete(rentalTransaction);
    }

    @Override
    public RentalTransactionResponse getRentalTransactionByCode(String transactionCode) {
        return rentalTransactionRepository.findByTransactionCode(transactionCode)
                .map(rentalTransactionMapper::toResponse)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "RentalTransaction not found with code: " + transactionCode));
    }


    @Override
    public String generateTransactionCode() {
        String code;
        do {
            code = "TX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (rentalTransactionRepository.existsByTransactionCode(code));

        return code;
    }

}
