package com.backend.store.controller;

import com.backend.store.DTO.*;
import com.backend.store.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private static final Logger logger =
            LoggerFactory.getLogger(OrderController.class);

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // ✅ Create Order
    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponseDTO>> createOrder(
            @Valid @RequestBody OrderRequest request) {

        logger.info(
                "Creating order for customer: {}",
                request.getCustomerName()
        );

        OrderResponseDTO response =
                orderService.createOrder(request);

        return ResponseEntity.ok(

                ApiResponse.<OrderResponseDTO>builder()
                        .status("success")
                        .data(response)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    // ✅ Get Orders By Username
    @GetMapping("/user/{username}")
    public ResponseEntity<
            ApiResponse<List<OrderResponseDTO>>
            > getOrdersByUsername(
            @PathVariable String username
    ) {

        logger.info(
                "Fetching orders for user: {}",
                username
        );

        List<OrderResponseDTO> orders =
                orderService.getOrdersByUsername(username);

        return ResponseEntity.ok(

                ApiResponse.<List<OrderResponseDTO>>builder()
                        .status("success")
                        .data(orders)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    // ✅ Cancel Order
    @PutMapping("/cancel/{orderId}")
    public ResponseEntity<
            ApiResponse<OrderResponseDTO>
            > cancelOrder(
            @PathVariable Long orderId
    ) {

        logger.info(
                "Cancelling order with id: {}",
                orderId
        );

        OrderResponseDTO response =
                orderService.cancelOrder(orderId);

        return ResponseEntity.ok(

                ApiResponse.<OrderResponseDTO>builder()
                        .status("success")
                        .data(response)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }
}