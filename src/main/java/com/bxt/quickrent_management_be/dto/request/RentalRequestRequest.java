package com.bxt.quickrent_management_be.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
public class RentalRequestRequest {
    private Long itemId;
    private Long renterId;
    private Long rentalStartTime;
    private Long rentalEndTime;
    private BigDecimal totalPrice;
}
