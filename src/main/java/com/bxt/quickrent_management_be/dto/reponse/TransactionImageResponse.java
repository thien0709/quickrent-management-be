package com.bxt.quickrent_management_be.dto.reponse;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TransactionImageResponse {
    private Long transactionId;
    private String imageType;
    private String imageUrl;
}
