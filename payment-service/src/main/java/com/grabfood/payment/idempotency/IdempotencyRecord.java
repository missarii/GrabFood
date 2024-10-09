package com.grabfood.payment.idempotency;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Stores idempotency records for payment operations.
 * Any duplicate request with the same idempotency key returns the cached result
 * instead of re-processing, preventing double-charges.
 */
@Entity
@Table(name = "idempotency_records")
public class IdempotencyRecord {

    @Id
    private String idempotencyKey;

    @Column(nullable = false)
    private String requestPath;

    @Lob
    private String responseBody;

    private int httpStatusCode;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public IdempotencyRecord() {}

    public IdempotencyRecord(String key, String path, String response, int status) {
        this.idempotencyKey = key;
        this.requestPath = path;
        this.responseBody = response;
        this.httpStatusCode = status;
        this.createdAt = LocalDateTime.now();
    }

    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
