package com.bxt.quickrent_management_be.dto.request;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class CategoryRequest {
    private String name;
    private String description;
    private MultipartFile imageUrl;

}
