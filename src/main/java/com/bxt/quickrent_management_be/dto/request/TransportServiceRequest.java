package com.bxt.quickrent_management_be.dto.request;

import com.bxt.quickrent_management_be.common.validation.OnCreate;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
public class TransportServiceRequest {

    private Long driverId;

    @NotNull(groups = OnCreate.class, message = "Vĩ độ điểm đi không được để trống")
    @DecimalMin(value = "-90.0", message = "Vĩ độ không hợp lệ")
    @DecimalMax(value = "90.0", message = "Vĩ độ không hợp lệ")
    private BigDecimal fromLatitude;

    @NotNull(groups = OnCreate.class, message = "Kinh độ điểm đi không được để trống")
    @DecimalMin(value = "-180.0", message = "Kinh độ không hợp lệ")
    @DecimalMax(value = "180.0", message = "Kinh độ không hợp lệ")
    private BigDecimal fromLongitude;

    @NotNull(groups = OnCreate.class, message = "Vĩ độ điểm đến không được để trống")
    @DecimalMin(value = "-90.0", message = "Vĩ độ không hợp lệ")
    @DecimalMax(value = "90.0", message = "Vĩ độ không hợp lệ")
    private BigDecimal toLatitude;

    @NotNull(groups = OnCreate.class, message = "Kinh độ điểm đến không được để trống")
    @DecimalMin(value = "-180.0", message = "Kinh độ không hợp lệ")
    @DecimalMax(value = "180.0", message = "Kinh độ không hợp lệ")
    private BigDecimal toLongitude;

    @NotNull(groups = OnCreate.class, message = "Thời gian khởi hành không được để trống")
    private Instant departTime;

    @NotNull(groups = OnCreate.class, message = "Số chỗ trống không được để trống")
    @Positive(message = "Số chỗ trống phải lớn hơn 0")
    private Long availableSeat;

    @DecimalMin(value = "0.00", message = "Phí vận chuyển không được âm")
    private BigDecimal deliveryFee;

    @Size(max = 255, message = "Mô tả không được vượt quá 255 ký tự")
    private String description;
}
