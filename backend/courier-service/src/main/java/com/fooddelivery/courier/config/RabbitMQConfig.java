package com.fooddelivery.courier.config;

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
    public Queue courierQueue() {
        return QueueBuilder.durable(EventConstants.COURIER_QUEUE).build();
    }

    @Bean
    public Binding foodPreparedBinding(Queue courierQueue, TopicExchange exchange) {
        return BindingBuilder.bind(courierQueue).to(exchange).with(EventConstants.FOOD_PREPARED);
    }

    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
