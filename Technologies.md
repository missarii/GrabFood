# Technologies Reference
## GrabFood Platform — Full Technology Stack

---

## ☕ Core Runtime

| Technology | Version | Purpose |
|---|---|---|
| **Java** | 17 LTS | Core language (compiled against Java 17 bytecode for maximum compatibility) |
| **Jakarta EE APIs** | via Spring Boot 3 | JPA, Servlet, Validation, Transaction annotations |
| **Maven** | 3.9+ | Multi-module build system, dependency management |

---

## 🍃 Spring Ecosystem

| Technology | Version | Purpose |
|---|---|---|
| **Spring Boot** | 3.2.3 | Auto-configuration, embedded Tomcat, actuator |
| **Spring Cloud Gateway** | 2023.0.x | API Gateway reactive routing, filters |
| **Spring Data JPA** | via Boot 3 | Repository pattern, JPQL queries |
| **Spring Security** | via Boot 3 | Authentication, authorization, filter chain |
| **Spring Kafka** | via Boot 3 | Kafka producer/consumer integration |
| **Spring Web MVC** | via Boot 3 | RESTful controller layer |

---

## 🗄️ Databases & Persistence

| Technology | Version | Usage |
|---|---|---|
| **PostgreSQL** | 15 | Primary relational store for all transactional data |
| **Hibernate ORM** | via Spring Boot | JPA implementation, DDL auto-generation |
| **Redis** | 7 Alpine | Distributed caching (provisioned, future integrations) |
| **Elasticsearch** | 8.9.0 | Full-text and geo-search (provisioned, future search service) |

### Database Schema Coverage

| Service | Tables |
|---|---|
| auth-service | `users` |
| merchant-service | `merchants`, `categories`, `menu_items` |
| order-service | `orders`, `group_orders`, `group_order_participants` |
| payment-service | `payments`, `idempotency_records` |
| driver-service | `drivers` |
| delivery-service | `deliveries`, `driver_location_history` |
| promotion-service | `promotions` |
| rating-service | `ratings` |

---

## 📡 Messaging & Event Streaming

| Technology | Version | Purpose |
|---|---|---|
| **Apache Kafka** | 3.6.x (via Confluent 7.4.0) | Backbone for all asynchronous domain events |
| **Apache Zookeeper** | via Confluent 7.4.0 | Kafka cluster coordination |

### Kafka Topics

| Topic | Producer | Consumers |
|---|---|---|
| `order.created` | order-service | payment-service, notification-service |
| `order.paid` | payment-service | order-service (Saga), delivery-service, notification-service |
| `order.payment.failed` | payment-service | order-service (compensating Saga) |
| `order.status.changed` | order-service | notification-service |
| `driver.location.updated` | driver-service | delivery-service (ETA) |

---

## 🔐 Security

| Technology | Purpose |
|---|---|
| **JJWT 0.11.5** | JWT token generation and verification (HS256) |
| **Spring Security** | Filter chain, role-based access control |
| **BCrypt** | Password hashing (strength 10) |
| **Idempotency Records** | Prevent duplicate payment processing |
| **OWASP Dependency Check** | CI/CD security vulnerability scanning |
| **cert-manager + Let's Encrypt** | Automated TLS certificate provisioning for production |

---

## 🐋 Containerization & Orchestration

| Technology | Version | Purpose |
|---|---|---|
| **Docker** | Latest | Container images per microservice |
| **Multi-stage Dockerfile** | — | Maven build stage + JRE-only runtime stage (smaller images) |
| **Docker Compose** | v3.8 | Local development full-stack orchestration |
| **Kubernetes** | 1.28+ | Production container orchestration |
| **Helm** | 3.x | Kubernetes application packaging and deployment |

### Helm Chart Features
- Deployments with CPU/memory resource requests and limits
- `HorizontalPodAutoscaler` scales to 3× replicas on 70% CPU
- Liveness and Readiness probes via `/actuator/health`
- Kubernetes Secrets for database credentials
- Nginx Ingress with TLS termination

---

## 🚀 CI/CD Pipeline

| Stage | Tool | Action |
|---|---|---|
| Source control | GitHub | Branch strategy: `develop` → staging, `main` → production |
| Build & Test | GitHub Actions + Maven | `mvn clean verify` for all 10 services |
| Security scan | OWASP Dependency Check | Vulnerability report on every build |
| Image build | Docker Buildx | Multi-platform images pushed to GHCR |
| Deploy staging | Helm + kubectl | Auto-deploy on `develop` push |
| Deploy production | Helm Blue-Green | Manual approval gate, zero-downtime swap |
| Health validation | curl Actuator | Rollback if health check fails |

---

## 📊 Observability Stack (Production)

| Tool | Purpose |
|---|---|
| **Spring Boot Actuator** | Liveness, readiness, metrics, info endpoints |
| **Micrometer** | JVM, HTTP, Kafka metrics instrumentation |
| **Prometheus** | Metrics scraping (annotations on every pod) |
| **Grafana** | Dashboards for latency, throughput, error rates |
| **OpenTelemetry** | Distributed tracing instrumentation |
| **Jaeger** | Trace visualization and service dependency maps |
| **ELK Stack / Grafana Loki** | Centralized structured logging |

**Key SLOs Monitored:**
- Order creation p99 latency < 300ms
- Payment success rate > 99.5%
- Driver location stream lag < 2 seconds
- Service availability > 99.9%

---

## 🧱 Design Patterns Applied

| Pattern | Where Used |
|---|---|
| **Saga (Orchestration)** | `OrderSagaOrchestrator` — distributed transaction across Order + Payment + Delivery |
| **State Machine** | `OrderStateMachine` — validated order lifecycle transitions |
| **Repository Pattern** | Spring Data JPA repositories per aggregate |
| **Event-Driven Architecture** | All cross-service communication via Kafka topics |
| **Idempotency** | Payment service stores request keys to prevent duplicate charges |
| **Database-per-Service** | Each microservice owns its own DB tables |
| **API Gateway** | Single entry point with cross-cutting concerns (auth, rate limiting) |
| **Blue-Green Deployment** | Zero-downtime production releases |
| **CQRS-Ready** | Separate read/write paths can be added; event sourcing extensible |
| **Haversine Distance** | `DriverLocationSnapshot` computes real-world km between GPS coordinates |

---

## 📐 Non-Functional Requirements

| Requirement | Target | Implementation |
|---|---|---|
| Availability | 99.9% | Multi-replica pods, HPA, multi-AZ K8s |
| Order creation latency | p99 < 300ms | Spring Boot, optimized JPA queries |
| Tracking update lag | < 2 seconds | Kafka low-latency streams |
| Concurrent orders | 10,000+ | Horizontal scaling via HPA |
| Payment safety | PCI-DSS ready | Idempotency + HTTPS + secret management |
| Data privacy | PDPA/GDPR ready | User data isolated, deletable |

---

## 📦 Local Infrastructure (docker-compose.yml)

```yaml
Services:
  postgres:15-alpine        → Port 5432  (all service databases)
  redis:7-alpine            → Port 6379  (caching layer)
  confluentinc/cp-kafka     → Port 9092  (event streaming)
  confluentinc/cp-zookeeper → Port 2181  (Kafka coordination)
  elasticsearch:8.9.0       → Port 9200  (search engine)
```

All connected on a shared `grabfood-network` Docker bridge network.
