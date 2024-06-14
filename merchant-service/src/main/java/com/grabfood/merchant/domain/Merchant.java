package com.grabfood.merchant.domain;

import jakarta.persistence.*;
import java.util.UUID;
import java.time.LocalTime;

@Entity
@Table(name = "merchants")
public class Merchant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(name = "owner_user_id", nullable = false)
    private UUID ownerUserId;

    private boolean isOpen;

    private LocalTime openingTime;
    private LocalTime closingTime;

    public Merchant() {}

    public UUID getId() { return id; }
