package com.bxt.quickrent_management_be.dto.reponse;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ItemImageResponse {
    private Long id;
    private String imageUrl;
    private Boolean isPrimary;

}
