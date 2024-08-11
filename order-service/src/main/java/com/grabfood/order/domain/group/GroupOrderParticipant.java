package com.grabfood.order.domain.group;

import jakarta.persistence.*;
import java.util.UUID;

/**
 * Represents a single participant within a Group Order session.
 * Each participant can add items independently until the group is locked.
 */
@Entity
@Table(name = "group_order_participants")
public class GroupOrderParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private String displayName;

    @Enumerated(EnumType.STRING)
    private ParticipantStatus status;

    public enum ParticipantStatus {
        INVITED, JOINED, ITEMS_ADDED, READY
    }

    public GroupOrderParticipant() {
        this.status = ParticipantStatus.JOINED;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public ParticipantStatus getStatus() { return status; }
    public void setStatus(ParticipantStatus status) { this.status = status; }
}
