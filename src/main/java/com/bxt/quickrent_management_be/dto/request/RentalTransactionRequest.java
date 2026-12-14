package com.bxt.quickrent_management_be.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class RentalTransactionRequest {

    @NotNull(message = "Mã yêu cầu thuê không được để trống")
    private Long rentalRequestId;

    private String paymentMethod;
    private String paymentStatus;

    @Positive(message = "Số tiền giao dịch phải lớn hơn 0")
    private BigDecimal amount;

    @DecimalMin(value = "0.00", message = "Tiền cọc không được âm")
    private BigDecimal depositAmount;
}
