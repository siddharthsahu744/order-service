package com.example.OrderService.controller;

import com.example.OrderService.dto.OrderRequestDto;
import com.example.OrderService.dto.OrderResponseDto;
import com.example.OrderService.response.ApiResponse;
import com.example.OrderService.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@Slf4j
@RestController
@RequestMapping( "/orders")
@RequiredArgsConstructor
public class OrderController  {
    private final OrderService orderService;


    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponseDto>> createOrder(
            @Valid @RequestBody OrderRequestDto request,
            HttpServletRequest httpRequest) {

        OrderResponseDto response = orderService.createOrder(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        HttpStatus.CREATED.value(),
                        "Order created successfully",
                        httpRequest.getRequestURI(),
                        response
                ));
    }


    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderResponseDto>>> getAllOrders(
            HttpServletRequest request) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "All orders fetched successfully",
                        request.getRequestURI(),
                        orderService.getAllOrders()
                )
        );
    }


    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponseDto>> getOrderById(
            @PathVariable Long id,
            HttpServletRequest request) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Order fetched successfully",
                        request.getRequestURI(),
                        orderService.getOrderById(id)
                )
        );
    }


    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponseDto>> updateOrder(
            @PathVariable Long id,
            @Valid @RequestBody OrderRequestDto request,
            HttpServletRequest httpRequest) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Order updated successfully",
                        httpRequest.getRequestURI(),
                        orderService.updateOrder(id, request)
                )
        );
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteOrder(
            @PathVariable Long id,
            HttpServletRequest request) {

        orderService.deleteOrder(id);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Order deleted successfully",
                        request.getRequestURI()
                )
        );
    }


    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<OrderResponseDto>>> getOrdersByUserId(
            @PathVariable Long userId,
            HttpServletRequest request) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Orders fetched for user",
                        request.getRequestURI(),
                        orderService.getOrdersByUserId(userId)
                )
        );
    }


    @PostMapping("/bulk")
    public ResponseEntity<ApiResponse<List<OrderResponseDto>>> createBulkOrders(
            @Valid @RequestBody List<OrderRequestDto> requests,
            HttpServletRequest request) {

        List<OrderResponseDto> responses =
                orderService.createBulkOrders(requests);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        HttpStatus.CREATED.value(),
                        "Bulk orders created successfully",
                        request.getRequestURI(),
                        responses
                ));
    }
}