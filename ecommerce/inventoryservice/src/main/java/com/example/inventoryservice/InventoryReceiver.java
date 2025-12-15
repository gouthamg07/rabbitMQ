package com.example.inventoryservice;

import com.example.inventoryservice.service.InventoryService;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class InventoryReceiver {

    @Autowired
    InventoryService inventoryService;

    @Autowired
    RabbitTemplate rabbitTemplate;
    @RabbitListener(
            queues = "inventory.queue",
            containerFactory = "rabbitListenerContainerFactory"
    )
    public void handleOrderCreated(
            OrderCreatedEvent event,
            Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long tag
    ) throws IOException {

        System.out.println("Received order created event");

        try {
            // 1️⃣ Try to reduce stock
            boolean ok = inventoryService.reduceStock(event.getItems());

            if (!ok) {
                System.out.println("Inventory FAILED → sending failure message AND DLQ");

                // 2️⃣ Send failure message
                rabbitTemplate.convertAndSend(
                        "payment.exchange",
                        "payment.routingKey",
                        "Inventory check failed for order " + event.getOrderId()
                );

                // 3️⃣ Move original message to DLQ
                channel.basicReject(tag, false);

                return;
            }

            // 4️⃣ Inventory OK → send success message
            rabbitTemplate.convertAndSend(
                    "payment.exchange",
                    "payment.routingKey",
                    "Inventory OK for order " + event.getOrderId()
            );

            // 5️⃣ ACK original message
            channel.basicAck(tag, false);

        } catch (Exception ex) {
            System.err.println("Unexpected error → sending FAILURE MESSAGE + DLQ: " + ex.getMessage());

            try {
                // 6️⃣ Send failure message even on exceptions
                rabbitTemplate.convertAndSend(
                        "payment.exchange",
                        "payment.routingKey",
                        "Internal error for order " + event.getOrderId()
                );

                // 7️⃣ Send original message to DLQ
                channel.basicReject(tag, false);

            } catch (Exception sendEx) {
                System.err.println("ERROR SENDING FAILURE MESSAGE: " + sendEx.getMessage());
                channel.basicReject(tag, false);
            }
        }
    }
}
