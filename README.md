# Notify Service

A real-time webhook event delivery service built with Java and Spring Boot.

Producers publish events to topics. Subscribers register webhook URLs and receive
those events with guaranteed at-least-once delivery and exponential backoff retries.

---

## How to Run

### Prerequisites
- Java 21
- Maven (bundled with IntelliJ)

### Steps
1. Clone the repo
2. Open in IntelliJ → load as Maven project
3. Run `NotifyServiceApplication.java`
4. Server starts at `http://localhost:8080`
5. Browse the database at `http://localhost:8080/h2-console`
    - JDBC URL: `jdbc:h2:mem:testdb`
    - Username: `sa`
    - Password: (blank)

---

## API Reference

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/events` | Publish an event |
| `GET` | `/events?topic=x` | List events |
| `POST` | `/subscriptions` | Register a webhook |
| `GET` | `/subscriptions?topic=x` | List subscriptions |
| `DELETE` | `/subscriptions/{id}` | Unsubscribe |

---

## Quick Start

**1. Register a subscriber:**
```bash
curl -X POST http://localhost:8080/subscriptions \
  -H "Content-Type: application/json" \
  -d '{"topic": "order.placed", "webhookUrl": "https://webhook.site/your-id"}'
```

**2. Publish an event:**
```bash
curl -X POST http://localhost:8080/events \
  -H "Content-Type: application/json" \
  -d '{"topic": "order.placed", "payload": {"orderId": "abc-123", "amount": 49.99}}'
```

**3. Watch it arrive at your webhook URL within 2 seconds.**

---

## How It Works
```
Producer              Service                  Subscriber
   |                     |                          |
   |  POST /events        |                          |
   |-------------------> |                          |
   |                     | 1. Persist event         |
   |                     | 2. Fan-out: create       |
   |                     |    PENDING delivery      |
   |                     |    per subscriber        |
   |                     |                          |
   |              [DeliveryWorker polls every 2s]   |
   |                     |                          |
   |                     | 3. POST to webhookUrl -> |
   |                     | 4. On failure: backoff   |
   |                     |    retry up to 5x        |
   |                     | 5. Max retries: FAILED   |
   |                     |    (dead letter)         |
```

---

## Project Structure
```
src/main/java/com/notify/
├── NotifyServiceApplication.java   # Entry point
├── controller/
│   ├── EventController.java        # POST /events, GET /events
│   └── SubscriptionController.java # POST/GET/DELETE /subscriptions
├── service/
│   ├── EventService.java           # Publish events, fan-out logic
│   └── SubscriptionService.java    # Manage subscriptions
├── worker/
│   └── DeliveryWorker.java         # Background delivery + retry
├── model/
│   ├── Event.java                  # @Entity
│   ├── Subscription.java           # @Entity
│   ├── Delivery.java               # @Entity — delivery state machine
└── repository/
    ├── EventRepository.java
    ├── SubscriptionRepository.java
    └── DeliveryRepository.java
```

---

## Phase 2 Roadmap

- [ ] Swap H2 for PostgreSQL
- [ ] Add Flyway for schema migrations
- [ ] HMAC webhook signature (like Stripe)
- [ ] API key authentication for producers
- [ ] Replace `@Scheduled` poller with Redis Streams
- [ ] `/actuator/metrics` — delivery rate, queue depth
- [ ] Docker + docker-compose
- [ ] Deploy to Railway or Render