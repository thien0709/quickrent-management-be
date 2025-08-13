package com.bxt.quickrent_management_be.exception;
import org.springframework.http.HttpStatus;

public enum ErrorCode {
    INVALID_CREDENTIALS("Sai mật khẩu, vui lòng thử lại", HttpStatus.BAD_REQUEST),
    INVALID_REQUEST("Request không hợp lệ", HttpStatus.BAD_REQUEST),
    PASS_NOT_TRUE("Mật khẩu không đúng", HttpStatus.BAD_REQUEST),

    INSUFFICIENT_PERMISSIONS("Không có quyền truy cập", HttpStatus.FORBIDDEN),
    ACCOUNT_BLOCKED("Tài khoản bị khóa", HttpStatus.FORBIDDEN),

    USER_NOT_FOUND("Không tìm thấy người dùng", HttpStatus.NOT_FOUND),
    ITEM_NOT_FOUND("Không tìm thấy item", HttpStatus.NOT_FOUND),
    NOT_FOUND("Không tìm thấy", HttpStatus.NOT_FOUND),

    USERNAME_EXISTED("Tên đăng nhập đã tồn tại", HttpStatus.CONFLICT),
    EMAIL_EXISTED("Email đã tồn tại", HttpStatus.CONFLICT),

    TOKEN_GENERATION_ERROR("Lỗi tạo token", HttpStatus.UNAUTHORIZED),
    TOKEN_VALIDATION_ERROR("Token không hợp lệ", HttpStatus.UNAUTHORIZED),

    DATABASE_ERROR("Lỗi cơ sở dữ liệu", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_UPLOAD_ERROR("Lỗi tải file", HttpStatus.INTERNAL_SERVER_ERROR);



    private final HttpStatus status;
    private final String message;

    ErrorCode( String message,HttpStatus status) {
        this.status = status;
        this.message = message;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}
