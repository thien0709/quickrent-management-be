package com.bxt.quickrent_management_be.dto.enums;

public enum ItemAvailability {
    AVAILABLE,    // Sản phẩm đang có sẵn để cho thuê
    RENTED,       // Sản phẩm đang được cho thuê trong một giao dịch
    UNAVAILABLE   // Sản phẩm tạm thời không có sẵn (do chủ sở hữu cài đặt)
}