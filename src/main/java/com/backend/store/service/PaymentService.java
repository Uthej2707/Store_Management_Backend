package com.backend.store.service;

import com.backend.store.entity.Order;
import com.backend.store.entity.Payment;
import com.backend.store.repository.OrderRepository;
import com.backend.store.repository.PaymentRepository;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentService(PaymentRepository paymentRepository,
                          OrderRepository orderRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    public Payment makePayment(Long orderId, String cardHolderName, String cardNumber) {

        // 🔹 Step 1: Fetch Order
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // 🔹 Step 2: Check if already paid
        if ("PAID".equals(order.getStatus())) {
            throw new RuntimeException("Order already paid");
        }

        // 🔹 Step 3: Calculate total amount
        double totalAmount = order.getItems().stream()
                .mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity())
                .sum();

        // 🔹 Step 4: Create Payment
        Payment payment = new Payment();
        payment.setCardHolderName(cardHolderName);

        // 🔐 Store only last 4 digits
        String last4 = cardNumber.substring(cardNumber.length() - 4);
        payment.setCardLast4Digits(last4);

        payment.setAmount(totalAmount);
        payment.setStatus("SUCCESS");
        payment.setOrder(order);

        // 🔹 Step 5: Update Order Status
        order.setStatus("PAID");

        // 🔹 Step 6: Save Payment
        return paymentRepository.save(payment);
    }
}