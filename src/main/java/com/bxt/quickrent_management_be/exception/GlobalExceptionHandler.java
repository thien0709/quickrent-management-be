// quickrent_management_be/exception/GlobalExceptionHandler.java

package com.bxt.quickrent_management_be.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Object> handleBusinessException(BusinessException ex) {
        ErrorCode errorCode = ex.getErrorCode();
        return new ResponseEntity<>(createErrorBody(errorCode, ex.getMessage(), null), errorCode.getStatus());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleValidationExceptions(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> String.format("'%s': %s", error.getField(), error.getDefaultMessage()))
                .collect(Collectors.joining(", "));

        ErrorCode errorCode = ErrorCode.INVALID_REQUEST;
        return new ResponseEntity<>(createErrorBody(errorCode, message, null), errorCode.getStatus());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUncaughtException(Exception ex) {
        StringWriter sw = new StringWriter();
        ex.printStackTrace(new PrintWriter(sw));
        String stackTrace = sw.toString();

        ErrorCode errorCode = ErrorCode.UNKNOWN_ERROR;
        return new ResponseEntity<>(createErrorBody(errorCode, ex.getMessage(), stackTrace), errorCode.getStatus());
    }

    private Map<String, Object> createErrorBody(ErrorCode errorCode, String message, String stackTrace) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", errorCode.getStatus().value());
        body.put("errorCode", errorCode.getCode());
        body.put("message", message);
        if (stackTrace != null) {
            body.put("trace", stackTrace);
        }
        return body;
    }
}