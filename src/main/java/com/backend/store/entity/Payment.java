package com.backend.store.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cardHolderName;

    private String cardLast4Digits;  // 🔒 Security best practice

    private double amount;

    private String status;  // SUCCESS, FAILED

    @OneToOne
    @JoinColumn(name = "order_id")
    private Order order;
}