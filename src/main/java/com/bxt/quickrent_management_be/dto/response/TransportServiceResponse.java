package com.bxt.quickrent_management_be.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
public class TransportServiceResponse {
    private Long id;
    private Long driverId;
    private BigDecimal fromLatitude;
    private BigDecimal fromLongitude;
    private BigDecimal toLatitude;
    private BigDecimal toLongitude;
    private Instant departTime;
    private Long availableSeat;
    private BigDecimal deliveryFee;
    private String description;
    private String status;
    private String createdAt;
}
