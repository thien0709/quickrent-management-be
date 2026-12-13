package com.bxt.quickrent_management_be.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;


@Getter
@Setter
public class RentalRequestResponse {
    private Long id;
    private Long itemId;
    private Long renterId;
    private Instant rentalStartTime;
    private Instant rentalEndTime;
    private BigDecimal totalPrice;
    private String paymentMethod;
    private String status;
    private BigDecimal latFrom;
    private BigDecimal lngFrom;
    private BigDecimal latTo;
    private BigDecimal lngTo;
    private Instant createdAt;
    private Instant updatedAt;

}
