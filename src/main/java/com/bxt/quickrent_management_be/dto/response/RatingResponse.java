package com.bxt.quickrent_management_be.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RatingResponse {
    private Long id;
    private String transactionType;
    private Long transactionId;
    private Long raterId;
    private Long ratedUserId;
    private Long itemId;
    private Integer ratingScore;
    private String reviewComment;
}
