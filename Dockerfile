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
