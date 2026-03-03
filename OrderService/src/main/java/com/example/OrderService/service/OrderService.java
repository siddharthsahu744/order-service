package com.example.OrderService.service;

import com.example.OrderService.dto.OrderRequestDto;
import com.example.OrderService.dto.OrderResponseDto;
import com.example.OrderService.entity.Order;

import java.util.List;

public interface OrderService {
    OrderResponseDto createOrder(OrderRequestDto request);

    List<OrderResponseDto> getAllOrders();

    OrderResponseDto getOrderById(Long id);

    OrderResponseDto updateOrder(Long id, OrderRequestDto request);

    void deleteOrder(Long id);

    List<OrderResponseDto> getOrdersByUserId(Long userId);

    List<OrderResponseDto> createBulkOrders(List<OrderRequestDto> requests);
}