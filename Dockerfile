# Multi-stage Dockerfile — Spring Boot Microservice
# Stage 1: Build
FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /app
