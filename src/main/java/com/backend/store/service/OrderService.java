package com.backend.store.service;

import com.backend.store.DTO.OrderItemDTO;
import com.backend.store.DTO.OrderItemRequest;
import com.backend.store.DTO.OrderRequest;
import com.backend.store.DTO.OrderResponseDTO;

import com.backend.store.entity.Order;
import com.backend.store.entity.OrderItem;
import com.backend.store.entity.Product;

import com.backend.store.exception.ResourceNotFoundException;

import com.backend.store.kafka.KafkaProducerService;
import com.backend.store.kafka.OrderEvent;

import com.backend.store.repository.OrderRepository;
import com.backend.store.repository.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    private final ProductRepository productRepository;

    private final KafkaProducerService kafkaProducerService;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        KafkaProducerService kafkaProducerService) {

        this.orderRepository = orderRepository;

        this.productRepository = productRepository;

        this.kafkaProducerService = kafkaProducerService;
    }

    // ✅ Create Order
    @Transactional
    public OrderResponseDTO createOrder(OrderRequest request) {

        // ✅ Validate customer name
        if (request.getCustomerName() == null
                || request.getCustomerName().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Customer name is required"
            );
        }

        // ✅ Validate items
        if (request.getItems() == null
                || request.getItems().isEmpty()) {

            throw new IllegalArgumentException(
                    "Order must contain at least one item"
            );
        }

        // ✅ Create Order Entity
        Order order = new Order();

        order.setCustomerName(request.getCustomerName());

        order.setAddress(request.getAddress());

        order.setComments(request.getComments());

        // ✅ Reservation-based system
        order.setStatus("CREATED");

        List<OrderItem> orderItems = new ArrayList<>();

        List<OrderItemDTO> itemDTOs = new ArrayList<>();

        double totalAmount = 0.0;

        // ====================================================
        // PROCESS ORDER ITEMS
        // ====================================================

        for (OrderItemRequest itemRequest : request.getItems()) {

            Product product = productRepository.findById(
                    itemRequest.getProductId()
            ).orElseThrow(() ->

                    new ResourceNotFoundException(
                            "Product not found with id: "
                                    + itemRequest.getProductId()
                    )
            );

            // ✅ STOCK VALIDATION
            if (product.getStock()
                    < itemRequest.getQuantity()) {

                throw new IllegalArgumentException(
                        "Insufficient stock for product: "
                                + product.getName()
                );
            }

            // ====================================================
            // INVENTORY RESERVATION
            // ====================================================

            product.setStock(
                    product.getStock()
                            - itemRequest.getQuantity()
            );

            productRepository.save(product);

            // ====================================================
            // CREATE ORDER ITEM
            // ====================================================

            OrderItem orderItem = new OrderItem();

            orderItem.setProduct(product);

            orderItem.setQuantity(
                    itemRequest.getQuantity()
            );

            orderItem.setOrder(order);

            orderItems.add(orderItem);

            // ====================================================
            // TOTAL CALCULATION
            // ====================================================

            double itemTotal =
                    product.getPrice()
                            * itemRequest.getQuantity();

            totalAmount += itemTotal;

            // ====================================================
            // RESPONSE DTO
            // ====================================================

            itemDTOs.add(
                    OrderItemDTO.builder()
                            .productName(product.getName())
                            .price(product.getPrice())
                            .quantity(itemRequest.getQuantity())
                            .build()
            );
        }

        // ====================================================
        // FINAL ORDER SAVE
        // ====================================================

        order.setItems(orderItems);

        order.setTotalAmount(totalAmount);

        Order savedOrder =
                orderRepository.save(order);

        // ====================================================
        // PUBLISH KAFKA EVENT
        // ====================================================

        OrderEvent event = new OrderEvent(
                "ORDER_CREATED",
                savedOrder.getId(),
                savedOrder.getCustomerName(),
                savedOrder.getTotalAmount()
        );

        kafkaProducerService.publishOrderEvent(event);

        // ====================================================
        // RESPONSE
        // ====================================================

        return OrderResponseDTO.builder()

                .orderId(savedOrder.getId())

                .username(savedOrder.getCustomerName())

                .status(savedOrder.getStatus())

                .items(itemDTOs)

                .totalAmount(totalAmount)

                .build();
    }

    // ✅ Get Orders By Username
    public List<OrderResponseDTO> getOrdersByUsername(
            String username) {

        List<Order> orders =
                orderRepository.findByCustomerName(username);

        return orders.stream().map(order -> {

            List<OrderItemDTO> itemDTOs =
                    order.getItems().stream().map(item ->

                            OrderItemDTO.builder()
                                    .productName(
                                            item.getProduct().getName()
                                    )
                                    .price(
                                            item.getProduct().getPrice()
                                    )
                                    .quantity(
                                            item.getQuantity()
                                    )
                                    .build()

                    ).toList();

            return OrderResponseDTO.builder()
                    .orderId(order.getId())
                    .username(order.getCustomerName())
                    .status(order.getStatus())
                    .totalAmount(order.getTotalAmount())
                    .items(itemDTOs)
                    .build();

        }).toList();
    }

    // ✅ Cancel Order + Restore Inventory
    @Transactional
    public OrderResponseDTO cancelOrder(Long orderId) {

        Order order = orderRepository.findById(orderId)

                .orElseThrow(() ->

                        new ResourceNotFoundException(
                                "Order not found with id: "
                                        + orderId
                        )
                );

        // ✅ Prevent duplicate cancellation
        if ("CANCELLED".equals(order.getStatus())) {

            throw new IllegalArgumentException(
                    "Order is already cancelled"
            );
        }

        // ====================================================
        // RESTORE INVENTORY
        // ====================================================

        for (OrderItem item : order.getItems()) {

            Product product = item.getProduct();

            product.setStock(

                    product.getStock()
                            + item.getQuantity()
            );

            productRepository.save(product);
        }

        // ====================================================
        // UPDATE ORDER STATUS
        // ====================================================

        order.setStatus("CANCELLED");

        Order updatedOrder =
                orderRepository.save(order);

        // ====================================================
        // RESPONSE DTO
        // ====================================================

        List<OrderItemDTO> itemDTOs =
                updatedOrder.getItems().stream().map(item ->

                        OrderItemDTO.builder()
                                .productName(
                                        item.getProduct().getName()
                                )
                                .price(
                                        item.getProduct().getPrice()
                                )
                                .quantity(
                                        item.getQuantity()
                                )
                                .build()

                ).toList();

        return OrderResponseDTO.builder()

                .orderId(updatedOrder.getId())

                .username(updatedOrder.getCustomerName())

                .status(updatedOrder.getStatus())

                .totalAmount(updatedOrder.getTotalAmount())

                .items(itemDTOs)

                .build();
    }
}