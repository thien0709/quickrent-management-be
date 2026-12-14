package com.bxt.quickrent_management_be.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RatingRequest {
    private String transactionType;
    private Long transactionId;
    private Long raterId;
    private Long ratedUserId;
    private Long itemId;
    private Integer ratingScore;
    private String reviewComment;

}
