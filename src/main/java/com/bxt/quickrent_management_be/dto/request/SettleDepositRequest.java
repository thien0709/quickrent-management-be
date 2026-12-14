package com.bxt.quickrent_management_be.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class SettleDepositRequest {

    @NotBlank(message = "Trạng thái tiền cọc không được để trống")
    private String depositStatus;

    @DecimalMin(value = "0.00", message = "Số tiền phạt không được âm")
    private BigDecimal penaltyAmount;
}
