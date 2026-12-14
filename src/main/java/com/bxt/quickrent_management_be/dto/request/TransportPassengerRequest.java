package com.bxt.quickrent_management_be.dto.request;

import com.bxt.quickrent_management_be.common.validation.OnCreate;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class TransportPassengerRequest {

    @NotNull(groups = OnCreate.class, message = "Mã chuyến vận chuyển không được để trống")
    private Long transportServiceId;

    private Long userId;

    @NotNull(groups = OnCreate.class, message = "Vĩ độ điểm đón không được để trống")
    @DecimalMin(value = "-90.0", message = "Vĩ độ không hợp lệ")
    @DecimalMax(value = "90.0", message = "Vĩ độ không hợp lệ")
    private BigDecimal pickupLatitude;

    @NotNull(groups = OnCreate.class, message = "Kinh độ điểm đón không được để trống")
    @DecimalMin(value = "-180.0", message = "Kinh độ không hợp lệ")
    @DecimalMax(value = "180.0", message = "Kinh độ không hợp lệ")
    private BigDecimal pickupLongitude;

    @NotNull(groups = OnCreate.class, message = "Vĩ độ điểm trả không được để trống")
    @DecimalMin(value = "-90.0", message = "Vĩ độ không hợp lệ")
    @DecimalMax(value = "90.0", message = "Vĩ độ không hợp lệ")
    private BigDecimal dropoffLatitude;

    @NotNull(groups = OnCreate.class, message = "Kinh độ điểm trả không được để trống")
    @DecimalMin(value = "-180.0", message = "Kinh độ không hợp lệ")
    @DecimalMax(value = "180.0", message = "Kinh độ không hợp lệ")
    private BigDecimal dropoffLongitude;
}
