package com.grabfood.payment.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.grabfood.payment.domain.Payment;
import com.grabfood.payment.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentListenerService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @KafkaListener(topics = "order.created", groupId = "payment-service-group")
    public void handleOrderCreated(String message) {
        try {
            JsonNode orderNode = objectMapper.readTree(message);
            UUID orderId = UUID.fromString(orderNode.get("id").asText());
            UUID customerId = UUID.fromString(orderNode.get("customerId").asText());
            BigDecimal amount = new BigDecimal(orderNode.get("totalAmount").asText());

            Optional<Payment> existing = paymentRepository.findByOrderId(orderId);
            if (existing.isEmpty()) {
                Payment payment = new Payment();
                payment.setOrderId(orderId);
                payment.setCustomerId(customerId);
                payment.setAmount(amount);
                payment.setMethod(Payment.PaymentMethod.WALLET); // Defaulting to Wallet for mock
                payment.setStatus(Payment.PaymentStatus.PENDING);
                paymentRepository.save(payment);
                
                System.out.println("Created Pending Payment for Order: " + orderId);
            }
        } catch (Exception e) {
            System.err.println("Failed to process order message: " + e.getMessage());
        }
    }
}
