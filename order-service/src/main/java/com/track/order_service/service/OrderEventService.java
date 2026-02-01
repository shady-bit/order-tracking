package com.track.order_service.service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderEventService {
    private final KafkaTemplate<String, String> kafkaTemplate;
    private static final String ORDER_TOPIC = "order-events";

    public OrderEventService(KafkaTemplate<String, String> kafkaTemplate){
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendOrderEvent(String eventMessage){
        kafkaTemplate.send(ORDER_TOPIC, eventMessage);
    }
}
