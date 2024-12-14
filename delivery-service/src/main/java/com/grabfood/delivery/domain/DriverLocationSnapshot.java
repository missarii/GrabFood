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
     * Haversine formula to compute distance in kilometers between two geo-points.
     */
    public static double haversineDistanceKm(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371.0; // Earth radius in km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    /**
     * Compute ETA in minutes assuming average speed of 30 km/h in city traffic.
     */
    public static int etaMinutes(double distanceKm) {
        double avgSpeedKmh = 30.0;
        return (int) Math.ceil((distanceKm / avgSpeedKmh) * 60);
    }

    // Getters & Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getDriverId() { return driverId; }
    public void setDriverId(UUID driverId) { this.driverId = driverId; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public LocalDateTime getRecordedAt() { return recordedAt; }
    public void setRecordedAt(LocalDateTime recordedAt) { this.recordedAt = recordedAt; }
    public Double getDistanceToDestinationKm() { return distanceToDestinationKm; }
    public void setDistanceToDestinationKm(Double distanceToDestinationKm) { this.distanceToDestinationKm = distanceToDestinationKm; }
    public Integer getEstimatedMinutesRemaining() { return estimatedMinutesRemaining; }
    public void setEstimatedMinutesRemaining(Integer estimatedMinutesRemaining) { this.estimatedMinutesRemaining = estimatedMinutesRemaining; }
}
