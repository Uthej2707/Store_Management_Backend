package com.backend.store.DTO;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponseDTO {

    private Long orderId;

    private String username;

    private String status;

    private Double totalAmount;

    private List<OrderItemDTO> items;
}