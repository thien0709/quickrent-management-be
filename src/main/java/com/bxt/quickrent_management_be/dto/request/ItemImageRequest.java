package com.bxt.quickrent_management_be.dto.request;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ItemImageRequest {
    private String imageUrl;
    private boolean isPrimary;
    private Long itemId;
}

