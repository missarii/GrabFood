package com.grabfood.payment.controller;

import com.grabfood.payment.domain.Payment;
import com.grabfood.payment.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @PostMapping("/{orderId}/confirm")
    public ResponseEntity<?> confirmPayment(@PathVariable UUID orderId) {
        Optional<Payment> paymentOpt = paymentRepository.findByOrderId(orderId);
        if (paymentOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Payment payment = paymentOpt.get();
        if (payment.getStatus() == Payment.PaymentStatus.SUCCESS) {
            return ResponseEntity.badRequest().body("Payment already confirmed");
        }

        // Mocking Stripe/Adyen processing
        payment.setStatus(Payment.PaymentStatus.SUCCESS);
        payment.setTransactionId("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        
        Payment savedPayment = paymentRepository.save(payment);
        
        // Publish event to Kafka for Order Service and Delivery Service
        kafkaTemplate.send("order.paid", orderId.toString(), savedPayment);

        return ResponseEntity.ok(savedPayment);
    }
}
