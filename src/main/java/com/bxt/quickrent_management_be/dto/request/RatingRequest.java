package com.bxt.quickrent_management_be.dto.request;

import com.bxt.quickrent_management_be.common.validation.OnCreate;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RatingRequest {

    @NotBlank(groups = OnCreate.class, message = "Loại giao dịch không được để trống")
    private String transactionType;

    @NotNull(groups = OnCreate.class, message = "Mã giao dịch không được để trống")
    private Long transactionId;

    private Long raterId;

    @NotNull(groups = OnCreate.class, message = "Người được đánh giá không được để trống")
    private Long ratedUserId;

    private Long itemId;

    @NotNull(groups = OnCreate.class, message = "Điểm đánh giá không được để trống")
    @Min(value = 1, message = "Điểm đánh giá tối thiểu là 1")
    @Max(value = 5, message = "Điểm đánh giá tối đa là 5")
    private Integer ratingScore;

    @Size(max = 255, message = "Nhận xét không được vượt quá 255 ký tự")
    private String reviewComment;
}
