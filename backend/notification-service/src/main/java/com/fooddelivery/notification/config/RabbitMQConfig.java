package com.fooddelivery.notification.config;

import com.fooddelivery.contracts.EventConstants;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class RabbitMQConfig {

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EventConstants.EXCHANGE_NAME, true, false);
    }

    @Bean
    public TopicExchange deadLetterExchange() {
        return new TopicExchange("food.dlx", true, false);
    }

    @Bean
    public Queue notificationQueue() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-dead-letter-exchange", "food.dlx");
        args.put("x-dead-letter-routing-key", "notification.dead");
        return new Queue(EventConstants.NOTIFICATION_QUEUE, true, false, false, args);
    }

    @Bean
    public Queue notificationDlq() {
        return QueueBuilder.durable(EventConstants.NOTIFICATION_DLQ).build();
    }

    @Bean
    public Binding notificationQueueBinding(Queue notificationQueue, TopicExchange exchange) {
        return BindingBuilder.bind(notificationQueue).to(exchange).with("*.*.v1");
    }

    @Bean
    public Binding dlqBinding(Queue notificationDlq, TopicExchange deadLetterExchange) {
        return BindingBuilder.bind(notificationDlq).to(deadLetterExchange).with("notification.dead");
    }

    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
