package com.example.orderservice.dto;



public record PaymentSucceededEvent(String orderId, String paymentId) {}
