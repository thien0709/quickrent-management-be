// File: src/main/java/com/bxt/.../exception/ErrorCode.java

package com.bxt.quickrent_management_be.exception;

import org.springframework.http.HttpStatus;
import lombok.Getter;

@Getter
public enum ErrorCode {

    INVALID_REQUEST("BAD_REQUEST_001", "Yêu cầu không hợp lệ", HttpStatus.BAD_REQUEST),
    INVALID_CREDENTIALS("AUTH_001", "Tên đăng nhập hoặc mật khẩu không chính xác", HttpStatus.BAD_REQUEST),
    ACCOUNT_BLOCKED("AUTH_002", "Tài khoản của bạn đã bị khóa", HttpStatus.FORBIDDEN),
    INSUFFICIENT_PERMISSIONS("AUTH_003", "Bạn không có quyền thực hiện hành động này", HttpStatus.FORBIDDEN),
    TOKEN_VALIDATION_ERROR("AUTH_004", "Token không hợp lệ hoặc đã hết hạn", HttpStatus.UNAUTHORIZED),

    USER_NOT_FOUND("NOT_FOUND_001", "Không tìm thấy người dùng", HttpStatus.NOT_FOUND),
    ITEM_NOT_FOUND("NOT_FOUND_002", "Không tìm thấy sản phẩm", HttpStatus.NOT_FOUND),

    USERNAME_EXISTED("CONFLICT_001", "Tên đăng nhập này đã được sử dụng", HttpStatus.CONFLICT),
    EMAIL_EXISTED("CONFLICT_002", "Email này đã được sử dụng", HttpStatus.CONFLICT),

    DATABASE_ERROR("SERVER_001", "Lỗi hệ thống cơ sở dữ liệu", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_UPLOAD_ERROR("SERVER_002", "Lỗi trong quá trình tải file lên", HttpStatus.INTERNAL_SERVER_ERROR),
    TOKEN_GENERATION_ERROR("SERVER_003", "Lỗi trong quá trình tạo token", HttpStatus.INTERNAL_SERVER_ERROR),
    UNKNOWN_ERROR("SERVER_999", "Đã có lỗi không mong muốn xảy ra", HttpStatus.INTERNAL_SERVER_ERROR),
    CONSTRAINT_VIOLATION("CONFLICT_003", "Không thể xóa vì có dữ liệu liên quan", HttpStatus.CONFLICT);

    private final String code;
    private final String message;
    private final HttpStatus status;

    ErrorCode(String code, String message, HttpStatus status) {
        this.code = code;
        this.message = message;
        this.status = status;
    }
}