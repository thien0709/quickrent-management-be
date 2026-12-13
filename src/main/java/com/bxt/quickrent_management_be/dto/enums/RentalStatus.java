package com.bxt.quickrent_management_be.dto.enums;

public enum RentalStatus {
    PENDING,          // Chờ chủ sở hữu xác nhận
    CONFIRMED,        // Đã xác nhận, chờ chủ sở hữu đăng ảnh bàn giao
    READY_FOR_PICKUP, // Đã có ảnh, chờ người thuê lấy hàng
    RENTING,          // Người thuê đã nhận, đang trong quá trình thuê
    RETURNED,         // Người thuê đã đăng ảnh trả, chờ chủ sở hữu xác nhận
    COMPLETED,        // Giao dịch hoàn tất
    REJECTED,         // Bị từ chối
    CANCELLED         // Bị hủy
}