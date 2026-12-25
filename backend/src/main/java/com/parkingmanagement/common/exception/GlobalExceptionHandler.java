package com.parkingmanagement.common.exception;

import java.time.Instant;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.slf4j.MDC;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Map<String, Object>> handleApi(ApiException ex) {
        String correlationId=MDC.get("correlationId");
        return ResponseEntity.status(ex.getStatus()).body(Map.of("error", ex.getMessage(), "timestamp", Instant.now().toString(), "correlationId", correlationId==null?"":correlationId));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream().findFirst()
                .map(error -> error.getField() + ": " + error.getDefaultMessage()).orElse("Invalid request");
        String correlationId=MDC.get("correlationId");
        return ResponseEntity.badRequest().body(Map.of("error", message, "timestamp", Instant.now().toString(), "correlationId", correlationId==null?"":correlationId));
    }
}
