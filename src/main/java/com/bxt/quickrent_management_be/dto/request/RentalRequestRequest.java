package com.bxt.quickrent_management_be.dto.request;

import com.bxt.quickrent_management_be.common.validation.OnCreate;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
public class RentalRequestRequest {

    @NotNull(groups = OnCreate.class, message = "Mã sản phẩm không được để trống")
    private Long itemId;

    @NotNull(groups = OnCreate.class, message = "Thời gian bắt đầu thuê không được để trống")
    private Instant rentalStartTime;

    @NotNull(groups = OnCreate.class, message = "Thời gian kết thúc thuê không được để trống")
    private Instant rentalEndTime;

    private BigDecimal totalPrice;

    @DecimalMin(value = "-90.0", message = "Vĩ độ không hợp lệ")
    @DecimalMax(value = "90.0", message = "Vĩ độ không hợp lệ")
    private BigDecimal latTo;

    @DecimalMin(value = "-180.0", message = "Kinh độ không hợp lệ")
    @DecimalMax(value = "180.0", message = "Kinh độ không hợp lệ")
    private BigDecimal lngTo;

    private String status;

    @NotBlank(groups = OnCreate.class, message = "Phương thức thanh toán không được để trống")
    private String paymentMethod;
}
