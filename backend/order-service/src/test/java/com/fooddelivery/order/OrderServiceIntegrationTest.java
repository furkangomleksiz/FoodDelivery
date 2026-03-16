package com.fooddelivery.order;

import com.fooddelivery.order.domain.Order;
import com.fooddelivery.order.domain.OrderStatus;
import com.fooddelivery.order.domain.OutboxEvent;
import com.fooddelivery.order.dto.CreateOrderRequest;
import com.fooddelivery.order.dto.OrderItemRequest;
import com.fooddelivery.order.dto.OrderResponse;
import com.fooddelivery.order.repository.OrderRepository;
import com.fooddelivery.order.repository.OutboxEventRepository;
import com.fooddelivery.order.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@SpringBootTest
@Testcontainers
class OrderServiceIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
        .withDatabaseName("order_db")
        .withUsername("test")
        .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.rabbitmq.host", () -> "localhost");
        registry.add("eureka.client.enabled", () -> "false");
    }

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @MockBean
    private HttpServletRequest request;

    @Test
    void shouldCreateOrderAndSaveOutboxEvent() {
        // Given
        when(request.getHeader("X-Correlation-Id")).thenReturn("test-correlation-id");

        UUID restaurantId = UUID.randomUUID();
        UUID menuItemId = UUID.randomUUID();

        OrderItemRequest itemRequest = new OrderItemRequest();
        itemRequest.setMenuItemId(menuItemId);
        itemRequest.setQuantity(2);
        itemRequest.setPrice(new BigDecimal("15.99"));

        CreateOrderRequest createRequest = new CreateOrderRequest();
        createRequest.setRestaurantId(restaurantId);
        createRequest.setItems(List.of(itemRequest));

        // When
        OrderResponse response = orderService.createOrder(createRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isNotNull();
        assertThat(response.getRestaurantId()).isEqualTo(restaurantId);
        assertThat(response.getStatus()).isEqualTo(OrderStatus.PENDING_PAYMENT);
        assertThat(response.getTotalAmount()).isEqualByComparingTo(new BigDecimal("31.98"));

        // Verify order is saved in database
        Order savedOrder = orderRepository.findById(response.getId()).orElseThrow();
        assertThat(savedOrder.getRestaurantId()).isEqualTo(restaurantId);
        assertThat(savedOrder.getItems()).hasSize(1);

        // Verify outbox event is created
        List<OutboxEvent> outboxEvents = outboxEventRepository.findAll();
        assertThat(outboxEvents).hasSize(1);
        assertThat(outboxEvents.get(0).getEventType()).isEqualTo("OrderCreatedEvent");
        assertThat(outboxEvents.get(0).getPublished()).isFalse();
        assertThat(outboxEvents.get(0).getCorrelationId()).isEqualTo("test-correlation-id");
    }
}
