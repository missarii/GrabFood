package com.grabfood.driver.controller;

import com.grabfood.driver.domain.Driver;
import com.grabfood.driver.repository.DriverRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/drivers")
public class DriverController {

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @PostMapping
    public ResponseEntity<Driver> registerDriver(@RequestBody Driver driver) {
        return ResponseEntity.ok(driverRepository.save(driver));
    }

    @PatchMapping("/{driverId}/status")
    public ResponseEntity<?> updateStatus(@PathVariable UUID driverId, @RequestParam String status) {
        Optional<Driver> driverOpt = driverRepository.findById(driverId);
        if (driverOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Driver driver = driverOpt.get();
        try {
            driver.setStatus(Driver.DriverStatus.valueOf(status.toUpperCase()));
            return ResponseEntity.ok(driverRepository.save(driver));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid status");
        }
    }

    @PostMapping("/{driverId}/location")
    public ResponseEntity<?> updateLocation(@PathVariable UUID driverId, @RequestParam double lat, @RequestParam double lng) {
        // Send location update to Kafka for tracking and delivery service to consume
        String locationMessage = String.format("{\"driverId\":\"%s\",\"lat\":%f,\"lng\":%f}", driverId, lat, lng);
        kafkaTemplate.send("driver.location.updated", driverId.toString(), locationMessage);
        
        return ResponseEntity.ok().build();
    }
}
