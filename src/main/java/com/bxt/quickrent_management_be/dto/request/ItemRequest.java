package com.bxt.quickrent_management_be.dto.request;

import com.bxt.quickrent_management_be.common.validation.OnCreate;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@Getter
@Setter
public class ItemRequest {

    @NotNull(groups = OnCreate.class, message = "Danh mục sản phẩm không được để trống")
    private Long categoryId;

    @NotBlank(groups = OnCreate.class, message = "Tiêu đề sản phẩm không được để trống")
    @Size(max = 255, message = "Tiêu đề sản phẩm không được vượt quá 255 ký tự")
    private String title;

    @Size(max = 255, message = "Mô tả sản phẩm không được vượt quá 255 ký tự")
    private String description;

    @DecimalMin(value = "0.00", message = "Tiền cọc không được âm")
    private BigDecimal depositAmount;

    @NotNull(groups = OnCreate.class, message = "Giá thuê theo giờ không được để trống")
    @Positive(message = "Giá thuê theo giờ phải lớn hơn 0")
    private BigDecimal rentalPricePerHour;

    private String conditionStatus;
    private String availabilityStatus;
    private Boolean isActive;
    private MultipartFile[] images;
}
