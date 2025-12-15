package com.example.inventoryservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.DefaultClassMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class RabbitConfig {
    @Bean
    public TopicExchange exchange() {
        return new TopicExchange("ecom.events");
    }

    @Bean
    public Queue inventoryQueue() {
        return QueueBuilder.durable("inventory.queue")
                .withArgument("x-dead-letter-exchange", "ecom.dlx")
                .withArgument("x-dead-letter-routing-key", "inventory.failed")
                .build();
    }

    @Bean
    public DirectExchange dlx() {
        return new DirectExchange("ecom.dlx");
    }

    @Bean
    public Queue inventoryDlq() {
        return QueueBuilder.durable("inventory.dlq").build();
    }

    @Bean
    public Binding bindInventory() {
        return BindingBuilder.bind(inventoryQueue()).to(exchange()).with("order.created");
    }
    @Bean
    public Binding bindDlx(){
        return BindingBuilder.bind(inventoryDlq()).to(dlx()).with("inventory.failed");
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory,
                                                                               Jackson2JsonMessageConverter converter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setAcknowledgeMode(AcknowledgeMode.MANUAL);
        factory.setMessageConverter(converter);  // Use the converter with ClassMapper
        return factory;
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2Converter(DefaultClassMapper classMapper) {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        converter.setClassMapper(classMapper);
        return converter;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         Jackson2JsonMessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }

    @Bean
    public DefaultClassMapper classMapper() {
        DefaultClassMapper classMapper = new DefaultClassMapper();
        Map<String, Class<?>> idClassMapping = new HashMap<>();
        idClassMapping.put("com.example.orderservice.dto.OrderCreatedEvent", com.example.inventoryservice.OrderCreatedEvent.class);
        classMapper.setIdClassMapping(idClassMapping);
        return classMapper;
    }




}
