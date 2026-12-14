package com.bxt.quickrent_management_be.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class TransportPackageResponse {
    private Long id;
    private Long transportServiceId;
    private Long senderId;
    private Long receiptId;
    private Long rentalRequestId;
    private BigDecimal fromLatitude;
    private BigDecimal fromLongitude;
    private BigDecimal toLatitude;
    private BigDecimal toLongitude;
    private BigDecimal packageWeight;
    private String packageDescription;
}
