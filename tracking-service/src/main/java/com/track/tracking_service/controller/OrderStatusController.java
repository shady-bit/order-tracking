package com.track.tracking_service.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.track.tracking_service.model.Order;
import com.track.tracking_service.repository.OrderRepository;

@RestController
@RequestMapping("/api/orders")
public class OrderStatusController {

    @Autowired
    private OrderRepository orderRepository;
    
    @GetMapping("/{orderId}")
    public ResponseEntity<String> getOrderStatus(@PathVariable Long orderId){
        if(orderId == null){
            return ResponseEntity.badRequest().body("Order ID is required");
        }else{
            Optional<Order> order = orderRepository.findById(orderId);
            if(order.isPresent()){
                return ResponseEntity.ok(order.get().getStatus());
            }else{
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Order not found");
            }
        }
    }

}
