package com.example.photos.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ":" + e.getDefaultMessage())
                .findFirst().orElse("参数校验失败");
        String rid = req.getHeader("X-REQUEST-ID");
        return ResponseEntity.badRequest().body(ApiResponse.error(ErrorCodes.VALIDATION_ERROR, msg, rid));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegal(IllegalArgumentException ex, HttpServletRequest req) {
        String rid = req.getHeader("X-REQUEST-ID");
        return ResponseEntity.badRequest().body(ApiResponse.error(ErrorCodes.VALIDATION_ERROR, ex.getMessage(), rid));
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<ApiResponse<Void>> handleSecurity(SecurityException ex, HttpServletRequest req) {
        String rid = req.getHeader("X-REQUEST-ID");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.error(ErrorCodes.PERMISSION_DENIED, ex.getMessage(), rid));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<Void>> handleRuntime(RuntimeException ex, HttpServletRequest req) {
        String rid = req.getHeader("X-REQUEST-ID");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error(ErrorCodes.SYSTEM_ERROR, ex.getMessage(), rid));
    }
}
