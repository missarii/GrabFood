package com.grabfood.delivery.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.grabfood.delivery.domain.Delivery;
import com.grabfood.delivery.repository.DeliveryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class DeliveryListenerService {

    @Autowired
    private DeliveryRepository deliveryRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @KafkaListener(topics = "order.paid", groupId = "delivery-service-group")
    public void handleOrderPaid(String message) {
        try {
            JsonNode paymentNode = objectMapper.readTree(message);
            UUID orderId = UUID.fromString(paymentNode.get("orderId").asText());

            Optional<Delivery> existing = deliveryRepository.findByOrderId(orderId);
            if (existing.isEmpty()) {
                Delivery delivery = new Delivery();
                delivery.setOrderId(orderId);
                // Mocking Driver Assignment
                delivery.setDriverId(UUID.randomUUID()); 
                delivery.setStatus(Delivery.DeliveryStatus.ASSIGNED);
                delivery.setEstimatedDeliveryTime(LocalDateTime.now().plusMinutes(45));
                deliveryRepository.save(delivery);
                
                System.out.println("Assigned Driver to Order: " + orderId);
            }
        } catch (Exception e) {
            System.err.println("Failed to process payment message: " + e.getMessage());
        }
    }
}
