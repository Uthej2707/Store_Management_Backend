package com.backend.store.DTO;

import lombok.Data;

@Data
public class OrderItemRequest {

    private Long productId;
    private int quantity;
}