# Microservices Architecture
## GrabFood Platform — Complete Service Breakdown

All services are independent Spring Boot applications communicating via REST (synchronous) and Apache Kafka (asynchronous events). Each service owns its own database tables (database-per-service pattern).

---

## 🌐 1. API Gateway (`api-gateway`) — Port 8080

