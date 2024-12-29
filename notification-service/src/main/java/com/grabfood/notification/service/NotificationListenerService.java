package com.grabfood.notification.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationListenerService {

    @Autowired
    private ObjectMapper objectMapper;

    @KafkaListener(topics = "order.created", groupId = "notification-service-group")
    public void onOrderCreated(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            String orderId = node.path("id").asText();
            String customerId = node.path("customerId").asText();
            System.out.printf("[NOTIFICATION] 📦 ORDER PLACED — Order %s for customer %s. Awaiting payment.%n", orderId, customerId);
            // TODO: Send push notification / SMS via Firebase / Twilio
        } catch (Exception e) {
            System.err.println("[NOTIFICATION] Failed to parse order.created: " + e.getMessage());
        }
    }

    @KafkaListener(topics = "order.paid", groupId = "notification-service-group")
    public void onOrderPaid(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            String orderId = node.path("orderId").asText();
            System.out.printf("[NOTIFICATION] 💳 PAYMENT SUCCESS — Order %s confirmed. Notifying merchant.%n", orderId);
            // TODO: Push to merchant app via WebSocket / FCM
        } catch (Exception e) {
            System.err.println("[NOTIFICATION] Failed to parse order.paid: " + e.getMessage());
        }
    }

    @KafkaListener(topics = "order.status.changed", groupId = "notification-service-group")
    public void onOrderStatusChanged(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            String orderId = node.path("orderId").asText();
            String status = node.path("status").asText();
            System.out.printf("[NOTIFICATION] 🔄 STATUS UPDATE — Order %s is now %s%n", orderId, status);
        } catch (Exception e) {
            System.err.println("[NOTIFICATION] Failed to parse order.status.changed: " + e.getMessage());
        }
    }
}
