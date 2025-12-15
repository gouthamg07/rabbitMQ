package com.example.notificationservice;



public record PaymentSucceededEvent(String orderId, String paymentId) {}
