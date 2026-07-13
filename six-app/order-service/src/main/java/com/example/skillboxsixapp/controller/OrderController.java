package com.example.skillboxsixapp.controller;

import com.example.skillboxsixapp.common.Order;
import com.example.skillboxsixapp.common.OrderEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    @PostMapping
    public String createOrder(@RequestBody Order order) {
        OrderEvent event = new OrderEvent(
                order.getProduct(),
                order.getQuantity()
        );
        kafkaTemplate.send("order-topic", order.getProduct(), event);

        return "Order sent to kafka " + order.getProduct() + " x" + order.getQuantity();
    }
}
