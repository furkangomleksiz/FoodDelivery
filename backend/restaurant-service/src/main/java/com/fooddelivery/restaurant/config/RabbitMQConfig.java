package com.fooddelivery.restaurant.config;

import com.fooddelivery.contracts.EventConstants;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EventConstants.EXCHANGE_NAME, true, false);
    }

    @Bean
    public Queue restaurantQueue() {
        return QueueBuilder.durable(EventConstants.RESTAURANT_QUEUE).build();
    }

    @Bean
    public Binding paymentAuthorizedBinding(Queue restaurantQueue, TopicExchange exchange) {
        return BindingBuilder.bind(restaurantQueue).to(exchange).with(EventConstants.PAYMENT_AUTHORIZED);
    }

    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
