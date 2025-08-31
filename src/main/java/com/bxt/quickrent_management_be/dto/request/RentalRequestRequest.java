package com.bxt.quickrent_management_be.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
public class RentalRequestRequest {
    private Long itemId;
    private Instant rentalStartTime;
    private Instant rentalEndTime;
    private BigDecimal totalPrice;
    private BigDecimal latTo;
    private BigDecimal lngTo;
    private String status;
    private String paymentMethod;


}
