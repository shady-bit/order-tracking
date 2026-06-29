# Order Tracking System

Distributed, event-driven order tracking built with **Java 17**, **Spring Boot**, **Apache Kafka**, and **PostgreSQL**. Clients place orders through a REST API; events are published to Kafka; a tracking service consumes those events, persists order state, and exposes status lookup—without tight coupling between services.

Built as a portfolio project to demonstrate microservice boundaries, async messaging, and containerized local infrastructure.

## Features

- **Order Service** — REST API to create orders and publish events to Kafka
- **Tracking Service** — Kafka consumer that persists orders and serves status queries
- **Notification Service** — scaffold for future email/SMS alerts on order events
- **Docker Compose** — PostgreSQL, Kafka, Zookeeper, and Kafka UI for local development
- **Event-driven flow** — `order-events` topic decouples order placement from tracking

## Architecture

```
┌─────────────────┐     order-events      ┌──────────────────┐
│  Order Service  │ ────────────────────► │ Tracking Service │
│   (port 8081)   │        (Kafka)          │   (port 8082)    │
└────────┬────────┘                         └────────┬─────────┘
         │ POST /api/orders                          │ GET /api/orders/{id}
         │                                             ▼
         │                                    ┌──────────────────┐
         └────────────────────────────────────│   PostgreSQL     │
                                              │   (port 5433)    │
                                              └──────────────────┘
```

| Service              | Port | Responsibility                       |
|----------------------|------|--------------------------------------|
| Order Service        | 8081 | Accept orders, publish Kafka events  |
| Tracking Service     | 8082 | Consume events, store & query status |
| Notification Service | —    | Future: notify users on order events |
| Kafka UI             | 8080 | Monitor topics and messages          |
| PostgreSQL           | 5433 | Persistent storage (`trackdb`)       |
| Kafka                | 9092 | Event bus (`order-events` topic)     |

## Tech Stack

| Layer          | Technologies                                   |
|----------------|------------------------------------------------|
| Language       | Java 17                                        |
| Framework      | Spring Boot 3, Spring Web, Spring Kafka, JPA   |
| Messaging      | Apache Kafka, Zookeeper                        |
| Database       | PostgreSQL 15                                  |
| Build          | Maven                                          |
| Infrastructure | Docker, Docker Compose                         |
| API Docs       | SpringDoc OpenAPI (order-service)              |
| Utilities      | Lombok                                         |

## Prerequisites

- JDK 17+
- Maven 3.8+
- Docker and Docker Compose

## Getting Started

### 1. Start infrastructure

From the project root:

```bash
docker compose up -d
```

Verify containers are running:

```bash
docker ps
```

- Kafka UI: http://localhost:8080

### 2. Initialize the database

Apply the schema (only needed on first run):

```bash
docker exec -i track_postgres psql -U trackuser -d trackdb < tracking-service/src/main/resources/schema.sql
```

Seed at least one user (orders reference `users.id`):

```sql
INSERT INTO users (name, email, phone)
VALUES ('Demo User', 'demo@example.com', '+1234567890');
```

**Connection details**

| Setting  | Value       |
|----------|-------------|
| Host     | localhost   |
| Port     | 5433        |
| Database | trackdb     |
| User     | trackuser   |
| Password | trackpass   |

### 3. Run the microservices

In separate terminals:

```bash
# Order Service
cd order-service
./mvnw spring-boot:run

# Tracking Service
cd tracking-service
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.

## API Usage

### Create an order

```http
POST http://localhost:8081/api/orders
Content-Type: application/json

{
  "userId": 1,
  "totalAmount": 99.99
}
```

**Response:** `201 Created` — `Order created successfully`

Publishes to the `order-events` topic:

```json
{
  "eventType": "ORDER_PLACED",
  "userId": 1,
  "totalAmount": 99.99
}
```

### Get order status

After the tracking service consumes the event:

```http
GET http://localhost:8082/api/orders/{orderId}
```

**Response:** `200 OK` — status string (e.g. `ORDER_PLACED`)

Use the `id` from the `orders` table as `{orderId}`.

### OpenAPI (Order Service)

- Swagger UI: http://localhost:8081/swagger-ui.html
- OpenAPI JSON: http://localhost:8081/v3/api-docs

### Example (PowerShell)

```powershell
Invoke-RestMethod -Uri "http://localhost:8081/api/orders" -Method POST `
  -Body '{"userId":1,"totalAmount":99.99}' -ContentType "application/json"

Invoke-RestMethod -Uri "http://localhost:8082/api/orders/1" -Method GET
```

## Project Structure

```
Track_project/
├── docker-compose.yml
├── order-service/              # REST API + Kafka producer
├── tracking-service/           # Kafka consumer + JPA + status API
├── notification-service/       # Placeholder for future notifications
└── README.md
```

## Configuration

Default settings live in each service's `application.properties`:

| Service          | Port | Kafka            | Database                 |
|------------------|------|------------------|--------------------------|
| order-service    | 8081 | localhost:9092   | —                        |
| tracking-service | 8082 | localhost:9092   | localhost:5433/trackdb   |

Kafka consumer group: `tracking-service-group`

## Troubleshooting

### Kafka exits with `InconsistentClusterIdException`

This happens when Kafka's stored cluster ID no longer matches Zookeeper (e.g. after recreating only one of them). Reset both:

```bash
docker compose stop kafka zookeeper kafka-ui
docker rm -f track_kafka track_zookeeper
docker volume rm track_project_kafka_data
docker compose up -d
```

Postgres data is preserved in a separate volume.

### Order not found after create

The tracking service processes events asynchronously. Wait a few seconds, then query status. Confirm the message appears in Kafka UI under topic `order-events`.

### Foreign key error on insert

Ensure a user exists in the `users` table before placing an order with that `userId`.

## Roadmap

- [ ] Wire notification-service to consume `order-events`
- [ ] Order status lifecycle (`SHIPPED`, `DELIVERED`)
- [ ] Structured logging and correlation IDs
- [ ] Integration tests with Testcontainers
- [ ] CI/CD pipeline

## Author

**Roshan Kumar** — Java Backend Engineer

- [GitHub](https://github.com/shady-bit)
- [LinkedIn](https://linkedin.com/in/roshan-singh-5336051a9)

## License

Portfolio and learning project. Add a license file if you open-source it publicly.
