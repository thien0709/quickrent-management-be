package com.bxt.quickrent_management_be.dto.request;

import com.bxt.quickrent_management_be.common.validation.OnCreate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Getter
@Setter
public class TransactionImageRequest {

    @NotBlank(groups = OnCreate.class, message = "Loại ảnh giao dịch không được để trống")
    private String imageType;

    @NotEmpty(groups = OnCreate.class, message = "Danh sách ảnh tải lên không được để trống")
    private List<MultipartFile> images;
}
