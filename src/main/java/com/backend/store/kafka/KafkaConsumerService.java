package com.backend.store.kafka;

import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.annotation.KafkaListener;

import org.springframework.stereotype.Service;

@Service
@Slf4j
public class KafkaConsumerService {

    @KafkaListener(
            topics = "order-topic",
            groupId = "store-group"
    )
    public void consumeOrderEvent(OrderEvent event) {

        log.info(
                "Received Order Event: {}",
                event
        );

        // ====================================================
        // SIMULATED BUSINESS LOGIC
        // ====================================================

        log.info(
                "Processing inventory for order: {}",
                event.getOrderId()
        );

        log.info(
                "Sending notification for customer: {}",
                event.getUsername()
        );

        log.info(
                "Analytics updated for amount: {}",
                event.getTotalAmount()
        );
    }
}