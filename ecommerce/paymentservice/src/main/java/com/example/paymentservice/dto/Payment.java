package com.example.paymentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Payment {

    private String paymentId;
    private String orderId;
    private String paymentStatus;
}
