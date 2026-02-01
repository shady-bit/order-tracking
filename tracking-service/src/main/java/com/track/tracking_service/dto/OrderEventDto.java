package com.track.tracking_service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO for order events received from Kafka.
 * Matches JSON: {"eventType":"ORDER_PLACED","userId":1,"totalAmount":100.50}
 */
 @Getter @Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderEventDto {

    private String eventType;
    private Long userId;
    private Double totalAmount;
}
