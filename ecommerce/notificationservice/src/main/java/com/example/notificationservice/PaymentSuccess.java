package com.example.notificationservice;

import org.springframework.amqp.rabbit.annotation.RabbitListener;

public class PaymentSuccess {

    @RabbitListener(queues = "notification.queue")
    public void onPaymentSucceeded(PaymentSucceededEvent ev) {
        System.out.println("Notify user: payment succeeded for order " + ev.orderId());
    }

}
