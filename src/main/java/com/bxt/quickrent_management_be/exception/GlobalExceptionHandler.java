package com.bxt.quickrent_management_be.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, Object>> handleBusinessException(BusinessException ex) {
        ErrorCode errorCode = ex.getErrorCode();
        return new ResponseEntity<>(createErrorBody(errorCode, ex.getMessage()), errorCode.getStatus());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> String.format("'%s': %s", error.getField(), error.getDefaultMessage()))
                .collect(Collectors.joining(", "));
        ErrorCode errorCode = ErrorCode.INVALID_REQUEST;
        return new ResponseEntity<>(createErrorBody(errorCode, message), errorCode.getStatus());
    }

    @ExceptionHandler({
            IllegalArgumentException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class
    })
    public ResponseEntity<Map<String, Object>> handleBadRequestExceptions(Exception ex) {
        String message = switch (ex) {
            case MethodArgumentTypeMismatchException mismatch ->
                    String.format("Tham số '%s' không đúng kiểu dữ liệu", mismatch.getName());
            case MissingServletRequestParameterException missing ->
                    String.format("Thiếu tham số bắt buộc '%s'", missing.getParameterName());
            case HttpMessageNotReadableException ignored ->
                    "Dữ liệu JSON gửi lên không hợp lệ";
            default -> ex.getMessage() != null ? ex.getMessage() : ErrorCode.INVALID_REQUEST.getMessage();
        };
        ErrorCode errorCode = ErrorCode.INVALID_REQUEST;
        return new ResponseEntity<>(createErrorBody(errorCode, message), errorCode.getStatus());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDeniedException(AccessDeniedException ex) {
        log.warn("Access denied: {}", ex.getMessage());
        ErrorCode errorCode = ErrorCode.INSUFFICIENT_PERMISSIONS;
        return new ResponseEntity<>(createErrorBody(errorCode, errorCode.getMessage()), errorCode.getStatus());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation: {}", ex.getMostSpecificCause().getMessage());
        ErrorCode errorCode = ErrorCode.CONSTRAINT_VIOLATION;
        return new ResponseEntity<>(createErrorBody(errorCode, errorCode.getMessage()), errorCode.getStatus());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, Object>> handleMaxUploadSizeExceeded(MaxUploadSizeExceededException ex) {
        log.warn("Upload size exceeded: {}", ex.getMessage());
        ErrorCode errorCode = ErrorCode.PAYLOAD_TOO_LARGE;
        return new ResponseEntity<>(createErrorBody(errorCode, errorCode.getMessage()), errorCode.getStatus());
    }

    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    public ResponseEntity<Map<String, Object>> handleNotFound(Exception ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now());
        body.put("status", HttpStatus.NOT_FOUND.value());
        body.put("errorCode", "NOT_FOUND_000");
        body.put("message", "Endpoint hoặc tài nguyên không tồn tại");
        return new ResponseEntity<>(body, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now());
        body.put("status", HttpStatus.METHOD_NOT_ALLOWED.value());
        body.put("errorCode", "BAD_REQUEST_405");
        body.put("message", "Phương thức HTTP không được hỗ trợ cho endpoint này");
        return new ResponseEntity<>(body, HttpStatus.METHOD_NOT_ALLOWED);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleUncaughtException(Exception ex) {
        log.error("Unhandled exception occurred", ex);
        ErrorCode errorCode = ErrorCode.UNKNOWN_ERROR;
        return new ResponseEntity<>(createErrorBody(errorCode, errorCode.getMessage()), errorCode.getStatus());
    }

    private Map<String, Object> createErrorBody(ErrorCode errorCode, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now());
        body.put("status", errorCode.getStatus().value());
        body.put("errorCode", errorCode.getCode());
        body.put("message", message);
        return body;
    }
}
