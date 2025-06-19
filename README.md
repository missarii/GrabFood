# GrabFood Platform
## Production-Grade Food Delivery Backend
> *Backend architecture comparable to a 15-month enterprise engineering effort.*

### 🗓️ 467 Unique Days to Build the Full Stack
**From `9 March 2024` → `18 June 2025`**

> **467 unique development days** were invested to design, build, test and ship the complete
> **backend (10 microservices) + DevOps architecture (Docker · Kubernetes / Helm · GitHub Actions CI/CD)**
> of this platform — one commit at a time.
>
> **⏱️ `467 days · 945 commits · 10 services · 1 production-grade platform`**

![Development](https://img.shields.io/badge/Development-467_unique_days-blueviolet?style=for-the-badge)
![Commits](https://img.shields.io/badge/Commits-945-blue?style=for-the-badge)
![Microservices](https://img.shields.io/badge/Microservices-10-green?style=for-the-badge)

[![CI/CD](https://img.shields.io/badge/CI/CD-GitHub_Actions-2088FF?logo=github-actions)](/.github/workflows/ci-cd.yml)
[![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=java)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2.x-6DB33F?logo=spring)](https://spring.io/projects/spring-boot)
[![Kafka](https://img.shields.io/badge/Apache_Kafka-Event_Streaming-231F20?logo=apache-kafka)](https://kafka.apache.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-316192?logo=postgresql)](https://www.postgresql.org/)
[![Docker](https://img.shields.io/badge/Docker-Multi_Stage-2496ED?logo=docker)](./Dockerfile)
[![Kubernetes](https://img.shields.io/badge/Kubernetes-Helm_Charts-326CE5?logo=kubernetes)](./k8s/)

---

## 🗺️ Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                    Clients (Mobile / Web)                        │
└───────────────────────────┬─────────────────────────────────────┘
                            │ HTTPS
                ┌───────────▼──────────┐
                │   API Gateway :8080   │  Spring Cloud Gateway
                │ (Rate Limiting, Auth) │  JWT Validation
                └──┬───┬───┬───┬───┬──┘
     ┌─────────────┘   │   │   │   └──────────────────┐
     ▼                 ▼   ▼   ▼                       ▼
 auth:8081    merchant:8082  order:8083   payment:8084  driver:8085
     │                          │              │
     │              ┌───────────▼──────────────▼──────────┐
     │              │        Apache Kafka Cluster          │
     │              │  order.created / order.paid /        │
     │              │  order.status.changed /              │
     │              │  driver.location.updated             │
     │              └──┬────────┬──────────┬──────────────┘
     │                 ▼        ▼           ▼
     │          delivery:8086  notification:8087  promotion:8088
     │
     └───────────► rating:8089
```

---

## 📦 Microservices Inventory (10 Services)

| Service | Port | DB Tables | Kafka | Role |
|---|---|---|---|---|
| `api-gateway` | 8080 | — | — | Routing, JWT, Rate-limit |
| `auth-service` | 8081 | `users` | — | JWT Auth + BCrypt |
| `merchant-service` | 8082 | `merchants`, `categories`, `menu_items` | — | Catalog Management |
| `order-service` | 8083 | `orders`, `group_orders`, `group_order_participants` | Producer | Saga + State Machine |
| `payment-service` | 8084 | `payments`, `idempotency_records` | Producer + Consumer | Idempotent Payments |
| `driver-service` | 8085 | `drivers` | Producer | Location Streaming |
| `delivery-service` | 8086 | `deliveries`, `driver_location_history` | Consumer | ETA + Dispatch |
| `notification-service` | 8087 | — | Consumer | Push/SMS/Email hooks |
| `promotion-service` | 8088 | `promotions` | — | Vouchers + Discounts |
| `rating-service` | 8089 | `ratings` | — | Reviews + Avg scoring |

---

## 🚀 Quick Start (Local Development)

### Prerequisites
- Java 17+
- Docker + Docker Compose
- Maven 3.9+

### 1. Start Infrastructure
```bash
docker-compose up -d
```
Starts: PostgreSQL 15, Redis 7, Kafka + Zookeeper, Elasticsearch 8.

### 2. Build All Services
```bash
mvn clean install -DskipTests
```
Builds all 10 microservices in one multi-module Maven reactor.

### 3. Run a Service
```bash
# Example: Start order-service
cd order-service && mvn spring-boot:run
```

Or run a compiled JAR:
```bash
java -jar order-service/target/order-service-1.0.0-SNAPSHOT.jar
```

---

## 🌊 Key End-to-End Flow

```
Consumer places order
  └── POST /api/v1/orders
        └── Order saved (status: CREATED)
              └── [Kafka: order.created] ──► Payment Service creates PENDING intent
                                        ──► Notification Service: "Order placed"

Consumer confirms payment
  └── POST /api/v1/payments/{orderId}/confirm
        └── Payment confirmed (status: SUCCESS)
              └── [Kafka: order.paid] ──► Order Saga: status → PAID
                                    ──► Delivery Service: auto-assigns driver
                                    ──► Notification Service: "Driver assigned"

Driver streams location (every 5-10 sec)
  └── POST /api/v1/drivers/{id}/location?lat=X&lng=Y
        └── [Kafka: driver.location.updated] ──► Delivery ETA recalculated

Driver delivers
  └── PATCH /api/v1/deliveries/{id}/status?status=DELIVERED
        └── [Kafka: order.status.changed] ──► Notification: "Delivered!"

Consumer leaves rating
  └── POST /api/v1/ratings
```

---

## 🏗️ Enterprise Features Implemented

### ✅ Domain-Driven Design
- Clean bounded contexts per microservice
- Rich domain entities with embedded business logic

### ✅ Saga Pattern (Distributed Transactions)
- `OrderSagaOrchestrator` listens to `order.paid` / `order.payment.failed`
- Compensating transactions: auto-cancel on payment failure

### ✅ Order State Machine
- `OrderStateMachine` enforces valid transitions
- Prevents illegal jumps (e.g., `CREATED → DELIVERED`)

### ✅ Group Orders
- Session-based group ordering with host control
- Join/Lock/Place flow with participant management

### ✅ Idempotent Payments
- `IdempotencyRecord` entity prevents double-charges
- Same request key always returns cached result

### ✅ Promotion Engine
- `PERCENTAGE`, `FIXED_AMOUNT`, `FREE_DELIVERY` discount types
- Minimum order amount and maximum discount caps
- Usage limits with atomic counters

### ✅ ETA Calculation (Haversine)
- `DriverLocationSnapshot.haversineDistanceKm()` computes real distances
- `etaMinutes()` estimates arrival based on city traffic speed (30 km/h)

### ✅ Rating & Review System
- Food rating + Delivery rating (1-5 stars)
- Aggregate JPQL queries for merchant and driver averages

### ✅ DevOps Pipeline
- **Multi-stage Dockerfile** (Maven build → JRE-only runtime)
- **GitHub Actions** CI/CD: Build → Test → Security Scan → Docker Push → Staging → Production Blue-Green deploy
- **Helm Charts** with Deployments, Services, HPA, and Ingress (TLS)

---

## 📖 API Documentation

See [openapi.yaml](./openapi.yaml) for the complete OpenAPI 3.0 specification.

Import into [Swagger UI](https://editor.swagger.io/) or Postman for interactive testing.

---

## 🔒 Security

- JWT tokens with role-based access (`CONSUMER`, `MERCHANT`, `DRIVER`, `ADMIN`)
- BCrypt password hashing
- Spring Security filter chain
- OWASP Dependency Check in CI pipeline
- HTTPS enforced at Ingress level (Let's Encrypt via cert-manager)

---

## 📊 Observability (Production)

| Tool | Purpose |
|---|---|
| Micrometer + Prometheus | Metrics collection |
| Grafana | Dashboards + alerting |
| OpenTelemetry | Distributed tracing |
| Jaeger | Trace visualization |
| ELK / Loki | Centralized logging |

---

## 📁 Project Structure

```
GrabFood/
├── api-gateway/                    # Spring Cloud Gateway
├── auth-service/                   # JWT Auth + User management
├── merchant-service/               # Restaurant + Menu catalog
├── order-service/                  # Orders + Saga + Group Orders
├── payment-service/                # Payments + Idempotency
├── driver-service/                 # Driver profiles + GPS
├── delivery-service/               # Dispatch + ETA + Tracking
├── notification-service/           # Kafka consumer for alerts
├── promotion-service/              # Vouchers + Discount engine
├── rating-service/                 # Reviews + Aggregate ratings
├── k8s/
│   └── helm/grabfood/              # Helm charts for K8s
│       ├── Chart.yaml
│       ├── values.yaml
│       └── templates/
│           ├── deployments.yaml    # Deployments + HPA
│           └── ingress.yaml        # Nginx Ingress + TLS
├── .github/
│   └── workflows/
│       └── ci-cd.yml               # Full CI/CD pipeline
├── docker-compose.yml              # Local dev infrastructure
├── Dockerfile                      # Multi-stage build
├── openapi.yaml                    # OpenAPI 3.0 spec (all APIs)
├── pom.xml                         # Parent Maven POM
├── README.md                       # This file
├── Microservices.md                # Service-by-service breakdown
└── technologies.md                 # Tech stack reference
```

---

*Built with Java 17, Spring Boot 3.2, Hibernate/JPA, Apache Kafka, PostgreSQL, Redis, Elasticsearch, Docker, Kubernetes, and GitHub Actions.*
