package com.grabfood.order.controller;

import com.grabfood.order.domain.Order;
import com.grabfood.order.domain.OrderRequest;
import com.grabfood.order.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody OrderRequest request) {
        Order order = new Order();
        order.setOrderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setCustomerId(request.getCustomerId());
        order.setMerchantId(request.getMerchantId());
        order.setFoodAmount(request.getFoodAmount());
        order.setDeliveryFee(request.getDeliveryFee());
        
        if (request.getFoodAmount() != null && request.getDeliveryFee() != null) {
            order.setTotalAmount(request.getFoodAmount().add(request.getDeliveryFee()));
        }

        Order savedOrder = orderRepository.save(order);
        
        // Publish event to Kafka
        kafkaTemplate.send("order.created", savedOrder.getId().toString(), savedOrder);

        return ResponseEntity.ok(savedOrder);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable UUID id) {
        return orderRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Order>> getCustomerOrders(@PathVariable UUID customerId) {
        return ResponseEntity.ok(orderRepository.findByCustomerId(customerId));
    }
}
