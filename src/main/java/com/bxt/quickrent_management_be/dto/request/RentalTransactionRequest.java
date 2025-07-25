package com.bxt.quickrent_management_be.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class RentalTransactionRequest {
    private Long rentalRequestId;
    private String paymentMethod;
    private String paymentStatus;
    private BigDecimal amount;
    private BigDecimal depositAmount;



}
