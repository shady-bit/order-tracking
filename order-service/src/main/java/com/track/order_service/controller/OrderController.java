package com.track.order_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.track.order_service.dto.OrderRequest;
import com.track.order_service.service.OrderEventService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    
    private final OrderEventService orderEventService;

    public OrderController(OrderEventService orderEventService){
        this.orderEventService = orderEventService;
    }

    @PostMapping
    public ResponseEntity<String> createOrder(@RequestBody OrderRequest orderRequest){

        String eventMessage = String.format(
            "{\"eventType\":\"ORDER_PLACED\",\"userId\":%d,\"totalAmount\":%.2f}",
            orderRequest.getUserId(),
            orderRequest.getTotalAmount()
        );
        orderEventService.sendOrderEvent(eventMessage);
        return ResponseEntity.status(HttpStatus.CREATED).body("Order created successfully");
    }
    
}
