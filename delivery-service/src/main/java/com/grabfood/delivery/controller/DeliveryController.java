package com.grabfood.delivery.controller;

import com.grabfood.delivery.domain.Delivery;
import com.grabfood.delivery.repository.DeliveryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/deliveries")
public class DeliveryController {

    @Autowired
    private DeliveryRepository deliveryRepository;

    @GetMapping("/order/{orderId}")
    public ResponseEntity<Delivery> getDeliveryStatus(@PathVariable UUID orderId) {
        return deliveryRepository.findByOrderId(orderId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{deliveryId}/status")
    public ResponseEntity<?> updateStatus(@PathVariable UUID deliveryId, @RequestParam String status) {
        Optional<Delivery> deliveryOpt = deliveryRepository.findById(deliveryId);
        if (deliveryOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Delivery delivery = deliveryOpt.get();
        try {
            Delivery.DeliveryStatus newStatus = Delivery.DeliveryStatus.valueOf(status.toUpperCase());
            delivery.setStatus(newStatus);
            
            if (newStatus == Delivery.DeliveryStatus.PICKED_UP) {
                delivery.setPickedUpAt(LocalDateTime.now());
            } else if (newStatus == Delivery.DeliveryStatus.DELIVERED) {
                delivery.setDeliveredAt(LocalDateTime.now());
            }

            return ResponseEntity.ok(deliveryRepository.save(delivery));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid status");
        }
    }
}
