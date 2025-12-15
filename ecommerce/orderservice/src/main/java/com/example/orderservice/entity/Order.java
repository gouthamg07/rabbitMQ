package com.example.orderservice.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Table(name = "orders")
@Data

public class Order {
    @Id
    private String id;
    private String userId;
    private BigDecimal total;
    private String status; // CREATED, PROCESSING, COMPLETED, FAILED

}
