package com.example.paymentservice.dto;

import java.math.BigDecimal;
import java.util.List;



public record OrderCreatedEvent(
        String orderId,
        String userId,
        List<OrderItem> items,
        BigDecimal total
) {
    public record OrderItem(String sku, int qty) {

    }
}

