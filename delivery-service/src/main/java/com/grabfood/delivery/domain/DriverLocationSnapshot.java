package com.grabfood.delivery.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Tracks real-time driver GPS coordinates streamed via Kafka.
 * Each entry represents a point-in-time location snapshot.
 */
@Entity
@Table(name = "driver_location_history")
public class DriverLocationSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID driverId;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Column(nullable = false)
    private LocalDateTime recordedAt;

    // Computed ETA fields
    private Double distanceToDestinationKm;
    private Integer estimatedMinutesRemaining;

    public DriverLocationSnapshot() {
        this.recordedAt = LocalDateTime.now();
    }

    /**
