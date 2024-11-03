package com.grabfood.driver.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "drivers")
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String licenseNumber;

    @Column(nullable = false, unique = true)
    private String vehiclePlateNumber;

    @Enumerated(EnumType.STRING)
    private DriverStatus status;

    public enum DriverStatus {
        OFFLINE, AVAILABLE, ON_JOB
    }

    public Driver() {
        this.status = DriverStatus.OFFLINE;
    }

    // Getters and Setters
