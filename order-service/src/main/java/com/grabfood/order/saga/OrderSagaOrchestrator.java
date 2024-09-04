package com.grabfood.order.saga;

import com.grabfood.order.domain.Order;
import com.grabfood.order.repository.OrderRepository;
import com.grabfood.order.statemachine.OrderStateMachine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Implements the Order Saga Orchestrator pattern.
 *
 * This service listens for events from Payment and Delivery services
 * and drives the order through its state machine accordingly.
 * If any step fails, it triggers compensating transactions (refunds, cancellations).
 *
 * Flow:
 *   order.created -> Payment Service processes payment
 *   order.paid    -> Order advances to PAID, Delivery Service assigns driver
 *   order.payment.failed -> Order CANCELLED + compensating action triggered
 */
@Service
public class OrderSagaOrchestrator {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @KafkaListener(topics = "order.paid", groupId = "order-saga-group")
    public void handlePaymentSuccess(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            UUID orderId = UUID.fromString(node.path("orderId").asText());

            Optional<Order> orderOpt = orderRepository.findById(orderId);
            if (orderOpt.isEmpty()) return;

            Order order = orderOpt.get();
            // Advance state: PAYMENT_PENDING -> PAID
            if (Order.OrderStatus.PAYMENT_PENDING == order.getStatus()) {
                OrderStateMachine.transition(order, Order.OrderStatus.PAID);
                orderRepository.save(order);

                // Notify downstream: merchant gets notified via notification-service
                kafkaTemplate.send("order.status.changed",
                    orderId.toString(),
                    buildStatusEvent(orderId, Order.OrderStatus.PAID));

                System.out.println("[SAGA] Order " + orderId + " advanced to PAID");
            }
        } catch (Exception e) {
            System.err.println("[SAGA] Error in handlePaymentSuccess: " + e.getMessage());
        }
    }

    @KafkaListener(topics = "order.payment.failed", groupId = "order-saga-group")
    public void handlePaymentFailure(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            UUID orderId = UUID.fromString(node.path("orderId").asText());

            Optional<Order> orderOpt = orderRepository.findById(orderId);
            if (orderOpt.isEmpty()) return;

            Order order = orderOpt.get();
            // Compensating transaction: cancel the order
            OrderStateMachine.transition(order, Order.OrderStatus.CANCELLED);
            orderRepository.save(order);

            kafkaTemplate.send("order.status.changed",
                orderId.toString(),
                buildStatusEvent(orderId, Order.OrderStatus.CANCELLED));

            System.out.println("[SAGA] COMPENSATING: Order " + orderId + " CANCELLED due to payment failure.");
        } catch (Exception e) {
            System.err.println("[SAGA] Error in handlePaymentFailure: " + e.getMessage());
        }
    }

    private String buildStatusEvent(UUID orderId, Order.OrderStatus status) {
        return String.format("{\"orderId\":\"%s\",\"status\":\"%s\"}", orderId, status);
    }
}
