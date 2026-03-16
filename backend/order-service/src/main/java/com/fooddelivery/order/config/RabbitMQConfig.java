package com.fooddelivery.order.config;

import com.fooddelivery.contracts.EventConstants;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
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
    public Queue orderPaymentAuthorizedQueue() {
        return QueueBuilder.durable(EventConstants.ORDER_PAYMENT_AUTHORIZED_QUEUE).build();
    }

    @Bean
    public Queue orderPaymentFailedQueue() {
        return QueueBuilder.durable(EventConstants.ORDER_PAYMENT_FAILED_QUEUE).build();
    }

    @Bean
    public Queue orderCourierAssignedQueue() {
        return QueueBuilder.durable(EventConstants.ORDER_COURIER_ASSIGNED_QUEUE).build();
    }

    @Bean
    public Queue orderDeliveryStatusQueue() {
        return QueueBuilder.durable(EventConstants.ORDER_DELIVERY_STATUS_QUEUE).build();
    }

    @Bean
    public Binding paymentAuthorizedBinding(Queue orderPaymentAuthorizedQueue, TopicExchange exchange) {
        return BindingBuilder.bind(orderPaymentAuthorizedQueue).to(exchange).with(EventConstants.PAYMENT_AUTHORIZED);
    }

    @Bean
    public Binding paymentFailedBinding(Queue orderPaymentFailedQueue, TopicExchange exchange) {
        return BindingBuilder.bind(orderPaymentFailedQueue).to(exchange).with(EventConstants.PAYMENT_FAILED);
    }

    @Bean
    public Binding courierAssignedBinding(Queue orderCourierAssignedQueue, TopicExchange exchange) {
        return BindingBuilder.bind(orderCourierAssignedQueue).to(exchange).with(EventConstants.COURIER_ASSIGNED);
    }

    @Bean
    public Binding deliveryStatusBinding(Queue orderDeliveryStatusQueue, TopicExchange exchange) {
        return BindingBuilder.bind(orderDeliveryStatusQueue).to(exchange).with(EventConstants.DELIVERY_STATUS_CHANGED);
    }

    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter());
        return factory;
    }
}
