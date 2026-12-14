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

@Getter
@Setter
public class TransportPackageRequest {

    @NotNull(groups = OnCreate.class, message = "Mã chuyến vận chuyển không được để trống")
    private Long transportServiceId;

    private Long senderId;

    @NotNull(groups = OnCreate.class, message = "Mã người nhận không được để trống")
    private Long receiptId;

    private Long rentalRequestId;

    @NotNull(groups = OnCreate.class, message = "Vĩ độ điểm gửi không được để trống")
    @DecimalMin(value = "-90.0", message = "Vĩ độ không hợp lệ")
    @DecimalMax(value = "90.0", message = "Vĩ độ không hợp lệ")
    private BigDecimal fromLatitude;

    @NotNull(groups = OnCreate.class, message = "Kinh độ điểm gửi không được để trống")
    @DecimalMin(value = "-180.0", message = "Kinh độ không hợp lệ")
    @DecimalMax(value = "180.0", message = "Kinh độ không hợp lệ")
    private BigDecimal fromLongitude;

    @NotNull(groups = OnCreate.class, message = "Vĩ độ điểm nhận không được để trống")
    @DecimalMin(value = "-90.0", message = "Vĩ độ không hợp lệ")
    @DecimalMax(value = "90.0", message = "Vĩ độ không hợp lệ")
    private BigDecimal toLatitude;

    @NotNull(groups = OnCreate.class, message = "Kinh độ điểm nhận không được để trống")
    @DecimalMin(value = "-180.0", message = "Kinh độ không hợp lệ")
    @DecimalMax(value = "180.0", message = "Kinh độ không hợp lệ")
    private BigDecimal toLongitude;

    @Positive(message = "Khối lượng gói hàng phải lớn hơn 0")
    private BigDecimal packageWeight;

    @Size(max = 255, message = "Mô tả gói hàng không được vượt quá 255 ký tự")
    private String packageDescription;
}
