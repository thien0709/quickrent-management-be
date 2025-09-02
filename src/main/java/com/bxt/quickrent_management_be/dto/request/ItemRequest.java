package com.bxt.quickrent_management_be.dto.request;


import lombok.Getter;
import lombok.Setter;
import org.locationtech.jts.geom.Point;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@Getter
@Setter
public class ItemRequest {
    private Long categoryId;
    private String title;
    private String description;
    private BigDecimal depositAmount;
    private BigDecimal rentalPricePerHour;
    private String conditionStatus;
    private String availabilityStatus;
    private Boolean isActive;
    private MultipartFile[] images;
}
