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

