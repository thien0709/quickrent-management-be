package com.bxt.quickrent_management_be.dto.request;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Getter
@Setter
public class TransactionImageRequest {
    private String imageType;
    private List<MultipartFile> images;
}
