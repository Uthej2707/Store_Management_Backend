package com.backend.store.DTO;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItemDTO {

    private String productName;
    private Double price;
    private Integer quantity;
}