# Microservices Architecture
## GrabFood Platform — Complete Service Breakdown

All services are independent Spring Boot applications communicating via REST (synchronous) and Apache Kafka (asynchronous events). Each service owns its own database tables (database-per-service pattern).

---

## 🌐 1. API Gateway (`api-gateway`) — Port 8080

**Framework:** Spring Cloud Gateway  
**Role:** Single entry point for all external clients (Mobile App, Web App).

| Responsibility | Implementation |
|---|---|
| Request routing | YAML-based route predicates to downstream services |
| Authentication | JWT Bearer token validation filter |
| Rate limiting | Per-client request throttling |
| CORS | Cross-origin headers for browser clients |

**Configured Routes:**
```yaml
/api/v1/auth/**      → auth-service:8081
/api/v1/merchants/** → merchant-service:8082
/api/v1/restaurants/** → merchant-service:8082
/api/v1/orders/**    → order-service:8083
/api/v1/payments/**  → payment-service:8084
/api/v1/drivers/**   → driver-service:8085
/api/v1/deliveries/** → delivery-service:8086
/api/v1/promotions/** → promotion-service:8088
/api/v1/ratings/**   → rating-service:8089
```

---

## 🔐 2. Auth Service (`auth-service`) — Port 8081

**Framework:** Spring Boot + Spring Security + JJWT  
**Database Tables:** `users`

| Responsibility | Implementation |
|---|---|
| User registration | Saves user with BCrypt-hashed password |
| JWT token generation | HS256-signed tokens with role claim |
| Role-based access | CONSUMER / MERCHANT / DRIVER / ADMIN |
| Spring Security integration | `UserDetailsServiceImpl` loads users from DB |

**Key Classes:**
- [`User.java`](auth-service/src/main/java/com/grabfood/auth/domain/User.java) — JPA entity
- [`JwtUtil.java`](auth-service/src/main/java/com/grabfood/auth/util/JwtUtil.java) — Token generation & parsing
- [`AuthController.java`](auth-service/src/main/java/com/grabfood/auth/controller/AuthController.java) — `/register`, `/login`
- [`SecurityConfig.java`](auth-service/src/main/java/com/grabfood/auth/config/SecurityConfig.java) — Spring Security filter chain

---

## 🏪 3. Merchant Service (`merchant-service`) — Port 8082

**Database Tables:** `merchants`, `categories`, `menu_items`

| Responsibility | Implementation |
|---|---|
| Restaurant onboarding | POST /merchants |
| Menu management | Categories + MenuItems in normalized relational schema |
| Open/closed status | `isOpen` flag with operating hours |
| Item availability toggle | `available` field on MenuItem |

**Key Entities:**
- `Merchant` — Restaurant profile with operating hours
- `Category` — Menu section (e.g., "Burgers", "Drinks")
- `MenuItem` — Individual dish with price and availability

---

## 🛒 4. Order Service (`order-service`) — Port 8083

**Database Tables:** `orders`, `group_orders`, `group_order_participants`  
**Kafka:** Produces `order.created`, `order.status.changed`; Consumes `order.paid`, `order.payment.failed`

This is the core domain service with the most business complexity.

### Order State Machine
```
CREATED → PAYMENT_PENDING → PAID → MERCHANT_ACCEPTED → PREPARING
       → READY_FOR_PICKUP → DRIVER_ASSIGNED → PICKED_UP
       → IN_TRANSIT → DELIVERED → COMPLETED

Any state → CANCELLED (until PREPARING)
```
`OrderStateMachine.transition()` validates each step and throws on illegal transitions.

### Saga Orchestration
`OrderSagaOrchestrator` listens to:
- `order.paid` → advance order to PAID, emit `order.status.changed`
- `order.payment.failed` → **compensating transaction**: cancel order, emit `order.status.changed`

### Group Order Feature
1. Host creates session → gets shareable group ID
2. Friends join via group ID within expiry window (default: 1 hour)
3. Host locks when everyone is ready
4. Host places the unified order

**Key Classes:**
- `OrderStateMachine` — Validated state transitions
- `OrderSagaOrchestrator` — Distributed Saga pattern
- `GroupOrderService` — Group session management
- `GroupOrderController` — Create / Join / Lock / Get

---

## 💳 5. Payment Service (`payment-service`) — Port 8084

**Database Tables:** `payments`, `idempotency_records`  
**Kafka:** Consumes `order.created`; Produces `order.paid`, `order.payment.failed`

### Payment Flow
1. Listens to `order.created` → auto-creates `PENDING` Payment record
2. Consumer calls `/confirm` → payment processed → `order.paid` emitted

### Idempotency Layer
Every payment API call should include an `Idempotency-Key` header.  
`IdempotencyRecord` stores the response so duplicate retries return the same result without recharging.

### Gateway Abstraction (Extensible)
| Method | Implementation |
|---|---|
| Wallet | Internal balance deduction (mock) |
| COD | Flagged for cash collection on delivery |
| Stripe/Adyen | Ready to wire up via gateway interface |

---

## 🚗 6. Driver Service (`driver-service`) — Port 8085

**Database Tables:** `drivers`  
**Kafka:** Produces `driver.location.updated`

| Endpoint | Role |
|---|---|
| `POST /drivers` | Driver registration |
| `PATCH /drivers/{id}/status` | Toggle OFFLINE/AVAILABLE/ON_JOB |
| `POST /drivers/{id}/location` | GPS stream (called every 5-10 sec by app) |

Each location update is published as a Kafka event so Delivery Service can compute ETAs in real-time.

---

## 📦 7. Delivery Service (`delivery-service`) — Port 8086

**Database Tables:** `deliveries`, `driver_location_history`  
**Kafka:** Consumes `order.paid`, `driver.location.updated`

### Auto-Dispatch
On `order.paid`: creates Delivery record, assigns nearest available driver, sets ETA.

### ETA Engine (Haversine Algorithm)
`DriverLocationSnapshot` computes:
```java
double distKm = haversineDistanceKm(driverLat, driverLng, destLat, destLng);
int etaMin = etaMinutes(distKm); // assumes 30 km/h average city speed
```

### Status Transitions
Drivers call `PATCH /deliveries/{id}/status` to advance:
`ASSIGNED → AT_RESTAURANT → PICKED_UP → ON_THE_WAY → DELIVERED`

---

## 🔔 8. Notification Service (`notification-service`) — Port 8087

**Kafka:** Consumes `order.created`, `order.paid`, `order.status.changed`  
**No database** — purely event-driven

| Trigger | Notification |
|---|---|
| `order.created` | "Your order has been placed!" |
| `order.paid` | "Payment confirmed, merchant notified" |
| `order.status.changed` | Real-time status updates (PREPARING, DELIVERED, etc.) |

Integration points (ready to connect):
- **Firebase Cloud Messaging (FCM)** — Push notifications
- **Twilio** — SMS for OTP and delivery updates
- **SendGrid** — Email receipts

---

## 🏷️ 9. Promotion Service (`promotion-service`) — Port 8088

**Database Tables:** `promotions`

| Discount Type | Behaviour |
|---|---|
| `PERCENTAGE` | e.g., 20% off food total |
| `FIXED_AMOUNT` | e.g., RM 5 off |
| `FREE_DELIVERY` | Waives delivery fee |

**Business Rules:**
- Minimum order amount check
- Maximum discount cap
- Usage limit with atomic counter increment
- Time-bounded validity (startDate / endDate)
- Merchant-specific or platform-wide promotions

---

## ⭐ 10. Rating Service (`rating-service`) — Port 8089

**Database Tables:** `ratings`

| Endpoint | Purpose |
|---|---|
| `POST /ratings` | Submit food + delivery ratings (1-5) after order completes |
| `GET /ratings/merchant/{id}/avg` | Merchant food quality aggregate |
| `GET /ratings/driver/{id}/avg` | Driver delivery rating aggregate |

Prevents duplicate ratings per order via unique-per-orderId check.

---

## 🔄 Kafka Event Map

```
order.created          ← order-service
                       → payment-service (create PENDING intent)
                       → notification-service (order placed alert)

order.paid             ← payment-service
                       → order-service (Saga: PAID state)
                       → delivery-service (auto-dispatch driver)
                       → notification-service (payment confirmed)

order.payment.failed   ← payment-service
                       → order-service (Saga: CANCELLED + compensate)
                       → notification-service (payment failed alert)

order.status.changed   ← order-service (Saga)
                       → notification-service (status push to consumer)

driver.location.updated ← driver-service
                         → delivery-service (ETA recalculation)
```

---

## 🛡️ Security Model

| Layer | Mechanism |
|---|---|
| Transport | HTTPS (TLS via cert-manager + Let's Encrypt) |
| Authentication | JWT HS256, 24h expiry |
| Authorization | Role-based (`CONSUMER`, `MERCHANT`, `DRIVER`, `ADMIN`) |
| Password storage | BCrypt (strength 10) |
| Payment safety | Idempotency keys prevent double-charges |
| CI/CD | OWASP Dependency Check on every build |

---

## ☸️ Kubernetes Deployment

**Helm Chart:** [`k8s/helm/grabfood/`](./k8s/helm/grabfood/)

Each microservice gets:
- `Deployment` with health probes (liveness + readiness via Actuator)
- `Service` (ClusterIP)
- `HorizontalPodAutoscaler` (scales 1x–3x replicas on CPU/memory)
- Environment variables injected from Kubernetes Secrets

**Production Ingress:** Nginx with TLS termination routes all traffic through API Gateway.
