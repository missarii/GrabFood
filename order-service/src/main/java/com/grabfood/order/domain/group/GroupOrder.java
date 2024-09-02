package com.grabfood.order.domain.group;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents a Group Order session where multiple participants
 * add items to a shared cart, after which the host locks and places the order.
 */
@Entity
@Table(name = "group_orders")
public class GroupOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID hostUserId;

    @Column(nullable = false)
    private UUID merchantId;

    @Enumerated(EnumType.STRING)
    private GroupOrderStatus status;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "group_order_id")
    private List<GroupOrderParticipant> participants = new ArrayList<>();

    public enum GroupOrderStatus {
        OPEN, LOCKED, ORDERED, CANCELLED
    }

    public GroupOrder() {
        this.status = GroupOrderStatus.OPEN;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.expiresAt = LocalDateTime.now().plusHours(1); // Default: 1 hour to collect orders
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean canJoin() {
        return status == GroupOrderStatus.OPEN && !isExpired();
    }

    // Getters & Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getHostUserId() { return hostUserId; }
    public void setHostUserId(UUID hostUserId) { this.hostUserId = hostUserId; }
    public UUID getMerchantId() { return merchantId; }
    public void setMerchantId(UUID merchantId) { this.merchantId = merchantId; }
    public GroupOrderStatus getStatus() { return status; }
    public void setStatus(GroupOrderStatus status) { this.status = status; this.updatedAt = LocalDateTime.now(); }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<GroupOrderParticipant> getParticipants() { return participants; }
    public void setParticipants(List<GroupOrderParticipant> participants) { this.participants = participants; }
}
