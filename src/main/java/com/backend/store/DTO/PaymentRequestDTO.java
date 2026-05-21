package com.backend.store.DTO;

import lombok.Data;

@Data
public class PaymentRequestDTO {
    private String cardHolderName;
    private String cardNumber;
}