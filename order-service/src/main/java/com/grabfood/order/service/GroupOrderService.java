package com.grabfood.order.service;

import com.grabfood.order.domain.group.GroupOrder;
import com.grabfood.order.domain.group.GroupOrderParticipant;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Handles Group Order lifecycle:
 * 1. Host creates a group order session.
 * 2. Participants join by sharing a group ID.
 * 3. Host locks the group when all are ready.
 * 4. Host places the collective order.
 */
@Service
public class GroupOrderService {

    @PersistenceContext
    private EntityManager em;

    @Transactional
    public GroupOrder createGroupOrder(UUID hostUserId, UUID merchantId, String hostDisplayName) {
        GroupOrder group = new GroupOrder();
        group.setHostUserId(hostUserId);
        group.setMerchantId(merchantId);

        GroupOrderParticipant host = new GroupOrderParticipant();
        host.setUserId(hostUserId);
        host.setDisplayName(hostDisplayName);
        host.setStatus(GroupOrderParticipant.ParticipantStatus.JOINED);
        group.getParticipants().add(host);

        em.persist(group);
        return group;
    }

    @Transactional
    public GroupOrder joinGroup(UUID groupOrderId, UUID userId, String displayName) {
        GroupOrder group = em.find(GroupOrder.class, groupOrderId);
        if (group == null) throw new IllegalArgumentException("Group not found: " + groupOrderId);
        if (!group.canJoin()) throw new IllegalStateException("Group is closed or expired");

        GroupOrderParticipant participant = new GroupOrderParticipant();
        participant.setUserId(userId);
        participant.setDisplayName(displayName);
        participant.setStatus(GroupOrderParticipant.ParticipantStatus.JOINED);
        group.getParticipants().add(participant);

        return group;
    }

    @Transactional
    public GroupOrder lockGroup(UUID groupOrderId, UUID requestingUserId) {
        GroupOrder group = em.find(GroupOrder.class, groupOrderId);
        if (group == null) throw new IllegalArgumentException("Group not found");
        if (!group.getHostUserId().equals(requestingUserId)) {
            throw new IllegalStateException("Only the host can lock the group order");
        }
        group.setStatus(GroupOrder.GroupOrderStatus.LOCKED);
        return group;
    }

    public GroupOrder findById(UUID id) {
        GroupOrder group = em.find(GroupOrder.class, id);
        if (group == null) throw new IllegalArgumentException("Group not found: " + id);
        return group;
    }
}
