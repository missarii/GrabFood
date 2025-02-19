package com.grabfood.rating.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ratings")
public class Rating {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID orderId;

    @Column(nullable = false)
    private UUID customerId;

    @Column(nullable = false)
    private UUID merchantId;

    private UUID driverId;

    @Column(nullable = false)
    private int foodRating;          // 1-5

    @Column(nullable = false)
    private int deliveryRating;      // 1-5

    private String comment;

    @Column(nullable = false)
    private LocalDateTime ratedAt;

    public Rating() {
        this.ratedAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
