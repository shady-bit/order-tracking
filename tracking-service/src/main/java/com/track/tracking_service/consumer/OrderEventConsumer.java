package com.track.tracking_service.consumer;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.track.tracking_service.dto.OrderEventDto;
import com.track.tracking_service.model.Order;
import com.track.tracking_service.repository.OrderRepository;

@Component
public class OrderEventConsumer {

	private static final String ORDER_TOPIC = "order-events";

	@Autowired
	private OrderRepository orderRepository;

	private final ObjectMapper objectMapper = new ObjectMapper();

	@KafkaListener(topics = ORDER_TOPIC, groupId = "tracking-service-group")
	public void consumeOrderEvent(String message) {
		System.out.println("Received message: " + message);
		try {
			// Parse JSON using Jackson (proper way)
			OrderEventDto event = objectMapper.readValue(message, OrderEventDto.class);

			if (event.getUserId() == null || event.getTotalAmount() == null) {
				System.err.println("Missing userId or totalAmount in message");
				return;
			}

			Order order = new Order();
			order.setUserId(event.getUserId());
			order.setStatus(event.getEventType() != null ? event.getEventType() : "ORDER_PLACED");
			order.setTotalAmount(BigDecimal.valueOf(event.getTotalAmount()));
			order.setCreatedAt(LocalDateTime.now());
			order.setUpdatedAt(LocalDateTime.now());
			orderRepository.save(order);
			System.out.println("Order saved with id: " + order.getId());
		} catch (Exception e) {
			System.err.println("Error processing message: " + e.getMessage());
			e.printStackTrace();
		}
	}
}
