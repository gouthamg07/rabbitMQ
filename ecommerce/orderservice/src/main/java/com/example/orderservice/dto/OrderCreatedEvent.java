package com.example.orderservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;


@Data
public class OrderCreatedEvent {
    @JsonProperty("orderId")
    String orderId;
    @JsonProperty("userId")
    String userId;
    @JsonProperty("items")
    List<OrderItem> items;
    @JsonProperty("total")
    BigDecimal total;


    @Data
    public static class OrderItem {
        @JsonProperty("productId")
        String productId;
        @JsonProperty("quantity")
        int qty;
        @JsonProperty("price")
        BigDecimal price;

    }
}

