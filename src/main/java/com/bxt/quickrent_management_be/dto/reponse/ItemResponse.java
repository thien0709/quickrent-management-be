package com.bxt.quickrent_management_be.dto.reponse;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Date;

@Getter
@Setter
public class ItemResponse {
    private Long id;
    private String title;
    private String description;
    private String imagePrimary;
    private BigDecimal depositAmount;
    private BigDecimal rentalPricePerHour;
    private String conditionStatus;
    private String availabilityStatus;
    private Boolean isActive;
    private Long ownerId;
    private Long categoryId;
    private String createdAt;
    private String updatedAt;

}
