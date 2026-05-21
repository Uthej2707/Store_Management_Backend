package com.backend.store.controller;

import com.backend.store.entity.Payment;
import com.backend.store.service.PaymentService;
import com.backend.store.DTO.PaymentRequestDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // 🔐 RBAC Validation (Only CUSTOMER can make payments)
    private void validateCustomer(String role) {
        if (!"CUSTOMER".equals(role)) {
            throw new IllegalArgumentException("Only CUSTOMER can make payments");
        }
    }

    // ✅ Make Payment
    @PostMapping("/{orderId}")
    public ResponseEntity<Payment> makePayment(
            @RequestHeader String role,
            @PathVariable Long orderId,
            @RequestBody PaymentRequestDTO request) {

        validateCustomer(role);

        Payment payment = paymentService.makePayment(
                orderId,
                request.getCardHolderName(),
                request.getCardNumber()
        );

        return ResponseEntity.ok(payment);
    }
}