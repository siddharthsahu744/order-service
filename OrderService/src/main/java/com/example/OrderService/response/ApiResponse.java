package com.example.OrderService.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private LocalDateTime timestamp;
    private int status;
    private String message;
    private String path;
    private T data;


    // ✅ SUCCESS WITH DATA
    public static <T> ApiResponse<T> success(int status, String message, String path, T data) {
        return ApiResponse.<T>builder()
                .timestamp(LocalDateTime.now())
                .status(status)
                .message(message)
                .path(path)
                .data(data)
                .build();
    }

    // ✅ SUCCESS DEFAULT 200
    public static <T> ApiResponse<T> success(String message, String path, T data) {
        return success(200, message, path, data);
    }

    // ✅ SUCCESS WITHOUT DATA
    public static <T> ApiResponse<T> success(String message, String path) {
        return success(200, message, path, null);
    }

    // ✅ ERROR RESPONSE
    public static <T> ApiResponse<T> error(int status, String message, String path) {
        return ApiResponse.<T>builder()
                .timestamp(LocalDateTime.now())
                .status(status)
                .message(message)
                .path(path)
                .data(null)
                .build();
    }
}