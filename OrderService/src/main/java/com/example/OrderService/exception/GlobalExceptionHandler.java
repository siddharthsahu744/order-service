package com.example.OrderService.exception;
import com.example.OrderService.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleNotFound(
            ResourceNotFoundException ex,
            HttpServletRequest request) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .status(404)
                        .message(ex.getMessage())
                        .path(request.getRequestURI())
                        .data(null)
                        .build());
    }

    // 2️⃣ Validation Error
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        String errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .status(400)
                        .message(errors)
                        .path(request.getRequestURI())
                        .data(null)
                        .build());
    }

    // 3️⃣ RestTemplate 4xx Error
    @ExceptionHandler(HttpClientErrorException.class)
    public ResponseEntity<ApiResponse<Object>> handleClientError(
            HttpClientErrorException ex,
            HttpServletRequest request) {

        return ResponseEntity.status(ex.getStatusCode())
                .body(ApiResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .status(ex.getStatusCode().value())
                        .message("User Service returned error: " + ex.getStatusText())
                        .path(request.getRequestURI())
                        .data(null)
                        .build());
    }

    // 4️⃣ RestTemplate 5xx Error
    @ExceptionHandler(HttpServerErrorException.class)
    public ResponseEntity<ApiResponse<Object>> handleServerError(
            HttpServerErrorException ex,
            HttpServletRequest request) {

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .status(500)
                        .message("User Service internal error")
                        .path(request.getRequestURI())
                        .data(null)
                        .build());
    }

    // 5️⃣ Service Down / Connection Issue
    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<ApiResponse<Object>> handleServiceDown(
            ResourceAccessException ex,
            HttpServletRequest request) {

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(ApiResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .status(503)
                        .message("User Service is not reachable")
                        .path(request.getRequestURI())
                        .data(null)
                        .build());
    }

    // 6️⃣ Generic Exception
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleException(
            Exception ex,
            HttpServletRequest request) {

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .status(500)
                        .message("Something went wrong")
                        .path(request.getRequestURI())
                        .data(null)
                        .build());
    }
}