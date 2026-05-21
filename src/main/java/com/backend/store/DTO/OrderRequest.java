package com.backend.store.DTO;

import lombok.Data;
import java.util.List;

@Data
public class OrderRequest {

    private String customerName;
    private String address;
    private String comments;

    private List<OrderItemRequest> items;
}