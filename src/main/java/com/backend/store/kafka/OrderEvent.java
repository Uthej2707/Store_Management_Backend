package com.backend.store.kafka;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderEvent {

    private String eventType;

    private Long orderId;

    private String username;

    private Double totalAmount;
}