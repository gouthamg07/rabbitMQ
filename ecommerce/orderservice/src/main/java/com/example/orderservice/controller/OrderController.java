package com.example.orderservice.controller;

import com.example.orderservice.dto.CreateOrderRequest;
import com.example.orderservice.dto.OrderCreatedEvent;
import com.example.orderservice.entity.Order;
import com.example.orderservice.repository.OrderRepository;
import lombok.Getter;
import lombok.Setter;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderRepository repo;
    private final RabbitTemplate rabbit;

    @Value("${rabbit.exchange}")
    private String exchange;

    @Value("${rabbit.routing.orderCreated}")
    private String routingKey;

    public OrderController(OrderRepository repo, RabbitTemplate rabbit) {
        this.repo = repo;
        this.rabbit = rabbit;
    }

    @PostMapping
    public Order createOrder(@RequestBody CreateOrderRequest req) {
        String id = UUID.randomUUID().toString();
        Order order = new Order();
        order.setId(id);
        order.setUserId(req.getUserId());
        order.setTotal(req.getTotal());
        order.setStatus("CREATED");
        repo.save(order);

        List<OrderCreatedEvent.OrderItem> orders = new ArrayList<>();
        for(int i=0; i<req.getItems().size(); i++) {
            OrderCreatedEvent.OrderItem item = new OrderCreatedEvent.OrderItem();
            item.setProductId(req.getItems().get(i).getProductId());
            item.setPrice(req.getItems().get(i).getPrice());
            item.setQty(req.getItems().get(i).getQty());
            orders.add(item);
        }

        OrderCreatedEvent orderCreatedEvent = new OrderCreatedEvent();
        orderCreatedEvent.setOrderId(id);
        orderCreatedEvent.setUserId(req.getUserId());
        orderCreatedEvent.setItems(orders);
        orderCreatedEvent.setTotal(req.getTotal());

        rabbit.convertAndSend(exchange, routingKey, orderCreatedEvent);
        return order;
    }
}
