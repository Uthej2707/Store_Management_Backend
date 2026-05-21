package com.backend.store.DTO;

import lombok.Data;

@Data
public class OrderItemResponse {

    private String productName;
    private int quantity;
    private double price;
}