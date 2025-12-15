package com.example.paymentservice;


import com.example.paymentservice.dto.Payment;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@Component
public class PaymentReceived {

    private final RabbitTemplate rabbitTemplate;

    public PaymentReceived(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }


    @RabbitListener(queues = "payment.queue",
            containerFactory = "rabbitListenerContainerFactory")
    public void handleOrderCreated(String message, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long tag) throws IOException, IOException {
        try {
//            if (shouldFail(event)) {
//                throw new RuntimeException("payment failed");
//            }

            log.info("Received message {}", message);
            int lastSpace = message.lastIndexOf(" ");

            String stockAvailbleMessage = message.substring(0, lastSpace);
            String orderId = message.substring(lastSpace + 1);

            System.out.println("stockAvailbleMessage " + stockAvailbleMessage);
            if(stockAvailbleMessage.contains("Inventory OK for order")) {
                log.info("Received stock availble message proceeding with payment request");
                String paymentId = UUID.randomUUID().toString();
                rabbitTemplate.convertAndSend("ecom.events", "payment.succeeded", new Payment(paymentId, orderId, stockAvailbleMessage));
            }
            channel.basicAck(tag, false);
        } catch (Exception e) {
            // reject -> DLX (so you can reprocess manually)
            channel.basicReject(tag, false);
        }
    }

    private boolean shouldFail(Object event) {
        // Fail randomly 30% of the time to simulate an error
        return Math.random() < 0.3;
    }

}
