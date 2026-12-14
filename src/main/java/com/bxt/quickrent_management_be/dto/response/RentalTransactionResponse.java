package com.bxt.quickrent_management_be.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class RentalTransactionResponse {
    private Long id;
    private String transactionCode;
    private Long rentalRequestId;
    private String paymentMethod;
    private String paymentStatus;
    private BigDecimal amount;
    private BigDecimal depositAmount;
    private String depositStatus;
    private BigDecimal penaltyAmount;
    private String createdAt;
    private String updatedAt;
}
