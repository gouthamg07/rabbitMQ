package com.example.orderservice.dto;

import lombok.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateOrderRequest {
    public String userId;
    public List<OrderCreatedEvent.OrderItem> items;
    public BigDecimal total;

}
