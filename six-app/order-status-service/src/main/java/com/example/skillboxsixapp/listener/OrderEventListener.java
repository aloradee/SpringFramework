package com.example.skillboxsixapp.listener;

import com.example.skillboxsixapp.common.OrderEvent;
import com.example.skillboxsixapp.common.OrderStatusEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventListener {

    private final KafkaTemplate<String, OrderStatusEvent> kafkaTemplate;

    @KafkaListener(topics = "order-topic", groupId = "order-status-service-group")
    public void listen(OrderEvent orderEvent) {
        log.info("Received order: {} x{}",
                orderEvent.getProduct(),
                orderEvent.getQuantity()
        );

        OrderStatusEvent statusEvent = new OrderStatusEvent(
                "PROCESSED",
                Instant.now()
        );

        kafkaTemplate.send("order-status-topic",
                orderEvent.getProduct(),
                statusEvent);
        log.info("Sent status event: {}", statusEvent.getStatus());
    }
}
