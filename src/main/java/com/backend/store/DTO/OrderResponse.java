package com.backend.store.DTO;

import lombok.Data;
import java.util.List;

@Data
public class OrderResponse {

    private Long id;
    private String customerName;
    private String status;
    private double totalAmount;
    private List<OrderItemResponse> items;
}