package com.backend.store.DTO;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDTO {

    private String name;
    private Double price;
    private Integer stock;

    // 🔥 ADD THIS
    private String categoryName;
}