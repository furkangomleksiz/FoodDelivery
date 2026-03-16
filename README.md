# Food Delivery Microservices Application

A production-ready, event-driven food delivery application built with Spring Boot microservices and React frontend. This project demonstrates microservices architecture patterns including event-driven choreography, outbox pattern, service discovery, API gateway, and distributed communication.

## Architecture Overview

### Services

1. **discovery-server** (Port 8761) - Eureka service discovery
2. **api-gateway** (Port 8080) - Spring Cloud Gateway with CORS, routing, and JWT validation
3. **auth-service** (Port 8086) - JWT authentication and user management
4. **order-service** (Port 8081) - Order management with outbox pattern
5. **restaurant-service** (Port 8082) - Restaurant and menu management
6. **payment-service** (Port 8083) - Payment processing with outbox pattern
7. **courier-service** (Port 8084) - Courier assignment and delivery tracking
8. **notification-service** (Port 8085) - Notifications with DLQ support
9. **frontend** (Port 3000) - React + Vite + TypeScript UI

### Infrastructure

- **PostgreSQL** (Port 5432) - Separate database per service
- **RabbitMQ** (Port 5672, Management UI: 15672) - Event-driven messaging

## Technology Stack

### Backend
- Java 21
- Spring Boot 3.2.2
- Spring Security + JWT Authentication
- Spring Cloud Netflix Eureka
- Spring Cloud Gateway
- Spring Data JPA
- Flyway Database Migrations
- RabbitMQ / Spring AMQP
- PostgreSQL
- OpenAPI/Swagger
- Resilience4j
- Testcontainers
- JJWT (JWT Library)

### Frontend
- React 18
- TypeScript
- Vite
- TanStack Query (React Query)
- Axios
- Zustand (State Management)
- React Router

## Key Features

### Microservices Patterns

1. **JWT Authentication**: Stateless authentication with JWT tokens
2. **Service Discovery**: Eureka server for dynamic service registration and discovery
3. **API Gateway**: Centralized routing, CORS handling, JWT validation, and correlation ID generation
4. **Event Choreography**: Distributed workflow management via event-driven service coordination
5. **Outbox Pattern**: Reliable event publishing with transactional outbox (order-service, payment-service)
6. **Event Deduplication**: Idempotent event consumers using event_dedupe tables
7. **Dead Letter Queue**: Retry mechanism with DLQ for notification-service
8. **Correlation IDs**: End-to-end request tracing via X-Correlation-Id header
9. **Health Checks**: Actuator endpoints for service health monitoring

### Event-Driven Workflow

```
1. User logs in → JWT token generated and stored
2. User places order (authenticated) → OrderCreated event
3. Payment service processes payment → PaymentAuthorized/PaymentFailed event
4. Restaurant service prepares food → FoodPrepared event
5. Courier service assigns courier → CourierAssigned event
6. Courier updates delivery status → DeliveryStatusChanged events (PICKED_UP, DELIVERED)
7. Order service updates order status based on events
8. Notification service logs all events (demonstrates retry/DLQ)
```

### RabbitMQ Configuration

- **Exchange**: `food.events` (topic exchange)
- **Queues**: 
  - order.queue
  - payment.queue
  - restaurant.queue
  - courier.queue
  - notification.queue
  - notification.dlq (dead letter queue)
- **Routing Keys**: 
  - order.created.v1
  - payment.authorized.v1
  - payment.failed.v1
  - food.prepared.v1
  - courier.assigned.v1
  - delivery.status.v1
  - notification.requested.v1

## Prerequisites

### Required
- Docker and Docker Compose
- JDK 21 (for local development)
- Node.js 20+ (for frontend local development)
- Maven 3.8+ (for local development)

### Optional (for local development without Docker)
- PostgreSQL 15+
- RabbitMQ 3.x

## Getting Started

### Run with Docker Compose (Recommended)

1. **Clone the repository**
   ```bash
   cd FoodDelivery
   ```

2. **Build all services**
   ```bash
   # Build backend services
   cd backend
   mvn clean package -DskipTests
   cd ..
   ```

3. **Start all services**
   ```bash
   docker compose up --build
   ```

4. **Wait for services to start** (first startup may take 2-3 minutes)
   - Discovery Server: http://localhost:8761
   - API Gateway: http://localhost:8080
   - RabbitMQ Management: http://localhost:15672 (guest/guest)
   - Frontend: http://localhost:3000

### Access Points

| Service | URL | Notes |
|---------|-----|-------|
| Frontend | http://localhost:3000 | Main UI (Login: demo@example.com / password123) |
| API Gateway | http://localhost:8080/api | REST API |
| Eureka Dashboard | http://localhost:8761 | Service registry |
| RabbitMQ Management | http://localhost:15672 | Message broker (guest/guest) |
| Auth Service Swagger | http://localhost:8086/swagger-ui | API docs |
| Order Service Swagger | http://localhost:8081/swagger-ui | API docs |
| Restaurant Service Swagger | http://localhost:8082/swagger-ui | API docs |
| Payment Service Swagger | http://localhost:8083/swagger-ui | API docs |
| Courier Service Swagger | http://localhost:8084/swagger-ui | API docs |
| Notification Service Swagger | http://localhost:8085/swagger-ui | API docs |

## Using the Application

### Frontend Workflow

1. **Login/Register** - Create account or login (Demo: demo@example.com / password123)
2. **Browse Restaurants** - View available restaurants on home page (public)
3. **View Menu** - Click on a restaurant to see menu items (public)
4. **Add to Cart** - Add items to your cart
5. **Checkout** - Review cart and place order (requires authentication)
6. **Track Order** - View real-time order status and timeline (requires authentication)

### Sample API Requests

#### Register/Login
```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123",
    "fullName": "John Doe"
  }'

# Login (or use demo user: demo@example.com / password123)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "demo@example.com",
    "password": "password123"
  }'

# Save the token from response
TOKEN="<token from response>"
```

#### Get All Restaurants (Public)
```bash
curl http://localhost:8080/api/restaurants
```

#### Get Restaurant Menu
```bash
curl http://localhost:8080/api/restaurants/{restaurantId}/menu
```

#### Create Order (Authenticated)
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "restaurantId": "a1b2c3d4-e5f6-4a5b-8c9d-0e1f2a3b4c5d",
    "items": [
      {
        "menuItemId": "d4e5f6a7-b8c9-7d8e-1f2a-3b4c5d6e7f8a",
        "quantity": 2,
        "price": 12.99
      }
    ]
  }'
```

#### Get Order Status (Authenticated)
```bash
curl http://localhost:8080/api/orders/{orderId} \
  -H "Authorization: Bearer $TOKEN"
```

#### Get Order Timeline
```bash
curl http://localhost:8080/api/orders/{orderId}/timeline
```

#### Get Payment Status
```bash
curl http://localhost:8080/api/payments/{orderId}
```

#### Get All Couriers
```bash
curl http://localhost:8080/api/couriers
```

## Development

### Local Development Setup

#### Backend Services

1. **Start infrastructure**
   ```bash
   docker compose up postgres rabbitmq discovery-server -d
   ```

2. **Run services locally**
   ```bash
   # In separate terminals
   cd backend/order-service && mvn spring-boot:run
   cd backend/restaurant-service && mvn spring-boot:run
   cd backend/payment-service && mvn spring-boot:run
   cd backend/courier-service && mvn spring-boot:run
   cd backend/notification-service && mvn spring-boot:run
   cd backend/api-gateway && mvn spring-boot:run
   ```

#### Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend will be available at http://localhost:5173 (Vite dev server)

### Running Tests

#### Integration Test (Order Service with Testcontainers)
```bash
cd backend/order-service
mvn test
```

This test demonstrates:
- Testcontainers for PostgreSQL
- Order creation
- Outbox event creation
- Transactional consistency

## Database Schema

Each service has its own database with the following key tables:

### Order Service
- `orders` - Order records
- `order_items` - Order line items
- `order_timeline` - Order status history
- `outbox_events` - Outbox pattern events
- `event_dedupe` - Event deduplication

### Restaurant Service
- `restaurants` - Restaurant records
- `menu_items` - Menu items
- `event_dedupe` - Event deduplication

### Payment Service
- `payments` - Payment records
- `outbox_events` - Outbox pattern events
- `event_dedupe` - Event deduplication

### Courier Service
- `couriers` - Courier records
- `event_dedupe` - Event deduplication

### Notification Service
- `notification_logs` - Notification audit log
- `event_dedupe` - Event deduplication

## Observability

### Correlation IDs
- Gateway generates correlation ID if not present
- Propagated through:
  - HTTP headers (X-Correlation-Id)
  - RabbitMQ message headers
  - Event payloads
  - MDC logging context

### Logging
All services log with correlation ID:
```
2024-02-06 10:30:15 [abc-123-def] INFO  OrderService - Order created: 123e4567-e89b-12d3-a456-426614174000
```

### Health Checks
All services expose actuator endpoints:
- `/actuator/health` - Service health
- `/actuator/info` - Service info

## Production Considerations

This demo includes production-ready patterns:

1. ✅ **JWT Authentication** - Stateless token-based auth
2. ✅ **Transactional Outbox** - Reliable event publishing
3. ✅ **Idempotent Consumers** - Event deduplication
4. ✅ **Correlation IDs** - End-to-end tracing
5. ✅ **Dead Letter Queues** - Error handling
6. ✅ **Health Checks** - Monitoring
7. ✅ **Database Migrations** - Flyway
8. ✅ **API Documentation** - OpenAPI/Swagger
9. ✅ **Validation** - Jakarta Validation
10. ✅ **Global Error Handling** - Exception handlers
11. ✅ **Service Discovery** - Eureka
12. ✅ **Password Hashing** - BCrypt

### What's Missing for Production
- API Rate Limiting
- Refresh Tokens (currently only access tokens with 24h expiration)
- Circuit Breakers (Resilience4j configured but not used everywhere)
- Distributed Tracing (Zipkin/Jaeger)
- Centralized Logging (ELK Stack)
- Monitoring (Prometheus + Grafana)
- Secret Management (Vault)
- CI/CD Pipelines
- Load Balancing
- SSL/TLS

## Troubleshooting

### Services Not Starting
```bash
# Check logs
docker compose logs -f [service-name]

# Restart specific service
docker compose restart [service-name]

# Clean restart
docker compose down -v
docker compose up --build
```

### Database Connection Issues
```bash
# Check PostgreSQL is running
docker compose ps postgres

# Verify databases created
docker compose exec postgres psql -U postgres -c "\l"
```

### RabbitMQ Issues
```bash
# Check RabbitMQ is running
docker compose ps rabbitmq

# View queues in management UI
# http://localhost:15672 (guest/guest)
```

### Port Conflicts
If ports are already in use, modify `docker-compose.yml`:
```yaml
ports:
  - "YOUR_PORT:CONTAINER_PORT"
```

## Testing the Event Flow

1. Place an order through the frontend or API
2. Monitor logs to see event flow:
   ```bash
   docker compose logs -f order-service payment-service restaurant-service courier-service
   ```
3. Check RabbitMQ Management UI to see message flow
4. View order timeline to see status updates

### Payment Failure Scenario
Orders over $100 will fail payment (simple demo logic):
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "restaurantId": "a1b2c3d4-e5f6-4a5b-8c9d-0e1f2a3b4c5d",
    "items": [
      {
        "menuItemId": "d4e5f6a7-b8c9-7d8e-1f2a-3b4c5d6e7f8a",
        "quantity": 10,
        "price": 12.99
      }
    ]
  }'
```

## License

This project is a demonstration/learning resource. Use freely for educational purposes.

## Contributing

This is a demo project. Feel free to fork and modify for your learning purposes.

## Contact

For questions about this architecture, refer to Spring Cloud documentation and microservices patterns literature.
