# Multi-stage Dockerfile — Spring Boot Microservice
# Stage 1: Build
FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
COPY api-gateway/pom.xml api-gateway/
COPY auth-service/pom.xml auth-service/
COPY merchant-service/pom.xml merchant-service/
COPY order-service/pom.xml order-service/
COPY payment-service/pom.xml payment-service/
COPY driver-service/pom.xml driver-service/
COPY delivery-service/pom.xml delivery-service/
COPY notification-service/pom.xml notification-service/
COPY promotion-service/pom.xml promotion-service/
COPY rating-service/pom.xml rating-service/
# Pre-download dependencies
RUN mvn dependency:go-offline -B
# Copy sources and build
COPY api-gateway/src api-gateway/src
COPY auth-service/src auth-service/src
COPY merchant-service/src merchant-service/src
COPY order-service/src order-service/src
COPY payment-service/src payment-service/src
COPY driver-service/src driver-service/src
COPY delivery-service/src delivery-service/src
COPY notification-service/src notification-service/src
COPY promotion-service/src promotion-service/src
COPY rating-service/src rating-service/src
ARG SERVICE_NAME
RUN mvn clean package -pl ${SERVICE_NAME} -DskipTests -B

# Stage 2: Runtime
FROM eclipse-temurin:17-jre-alpine AS runtime
WORKDIR /app
ARG SERVICE_NAME
ARG SERVICE_PORT
COPY --from=builder /app/${SERVICE_NAME}/target/*.jar app.jar
EXPOSE ${SERVICE_PORT}
ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]
