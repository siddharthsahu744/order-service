package com.example.OrderService.service;
import com.example.OrderService.dto.OrderRequestDto;
import com.example.OrderService.dto.OrderResponseDto;
import com.example.OrderService.dto.UserResponseDto;
import com.example.OrderService.entity.Order;
import com.example.OrderService.exception.ResourceNotFoundException;
import com.example.OrderService.repository.OrderRepository;
import com.example.OrderService.response.ApiResponse;
import jakarta.transaction.Transactional;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
@Data
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class OrderServiceImpl implements OrderService{
    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;
    @Value("${user.service.url}")
    private String userServiceUrl;


    @Override
    public OrderResponseDto createOrder(OrderRequestDto request) {

        validateUser(request.getUserId());

        Order order = Order.builder()
                .userId(request.getUserId())
                .orderAmount(request.getOrderAmount())
                .status("CREATED")
                .orderDate(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();

        return mapToDto(orderRepository.save(order));
    }


    @Override
    public List<OrderResponseDto> createBulkOrders(List<OrderRequestDto> requests) {

        return requests.stream()
                .map(this::createOrder)   // reuse single order logic
                .toList();
    }


    @Override
    public List<OrderResponseDto> getAllOrders() {

        return orderRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .toList();
    }


    @Override
    public OrderResponseDto getOrderById(Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        return mapToDto(order);
    }


    @Override
    public OrderResponseDto updateOrder(Long id, OrderRequestDto request) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        order.setOrderAmount(request.getOrderAmount());
        order.setStatus("UPDATED");

        return mapToDto(orderRepository.save(order));
    }


    @Override
    public void deleteOrder(Long id) {

        if (!orderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Order not found");
        }

        orderRepository.deleteById(id);
    }


    @Override
    public List<OrderResponseDto> getOrdersByUserId(Long userId) {

        return orderRepository.findByUserId(userId)
                .stream()
                .map(this::mapToDto)
                .toList();
    }


    private void validateUser(Long userId) {

        String url = userServiceUrl + "/users/" + userId;

        try {

            ResponseEntity<ApiResponse<UserResponseDto>> response =
                    restTemplate.exchange(
                            url,
                            HttpMethod.GET,
                            null,
                            new ParameterizedTypeReference<ApiResponse<UserResponseDto>>() {}
                    );

            ApiResponse<UserResponseDto> apiResponse = response.getBody();

            if (apiResponse == null || apiResponse.getData() == null) {
                throw new ResourceNotFoundException("User not found with id " + userId);
            }

        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("User not found with id " + userId);
        } catch (Exception ex) {
            throw new RuntimeException("Error while calling User Service: " + ex.getMessage());
        }
    }


    private OrderResponseDto mapToDto(Order order) {

        return new OrderResponseDto(
                order.getId(),
                order.getUserId(),
                order.getOrderAmount(),
                order.getStatus(),
                order.getOrderDate()
        );
    }
}
