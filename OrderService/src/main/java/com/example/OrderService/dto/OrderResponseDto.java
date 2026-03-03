package com.example.OrderService.dto;

import lombok.*;

import java.time.LocalDateTime;
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponseDto {
    private Long id;
    private Long userId;
    private Double orderAmount;
    private String status;
    private LocalDateTime orderDate;
}