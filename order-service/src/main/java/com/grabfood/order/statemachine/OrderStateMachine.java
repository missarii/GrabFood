package com.grabfood.order.statemachine;

import com.grabfood.order.domain.Order.OrderStatus;

import java.util.Map;
import java.util.Set;

/**
 * Defines the legal state transitions for the GrabFood Order lifecycle.
 * This enforces the business rule that orders can only move forward in a
 * predefined sequence, preventing invalid status jumps.
 */
public class OrderStateMachine {

    private static final Map<OrderStatus, Set<OrderStatus>> VALID_TRANSITIONS = Map.ofEntries(
        Map.entry(OrderStatus.CREATED,           Set.of(OrderStatus.PAYMENT_PENDING, OrderStatus.CANCELLED)),
        Map.entry(OrderStatus.PAYMENT_PENDING,   Set.of(OrderStatus.PAID, OrderStatus.CANCELLED)),
        Map.entry(OrderStatus.PAID,              Set.of(OrderStatus.MERCHANT_ACCEPTED, OrderStatus.CANCELLED)),
        Map.entry(OrderStatus.MERCHANT_ACCEPTED, Set.of(OrderStatus.PREPARING, OrderStatus.CANCELLED)),
        Map.entry(OrderStatus.PREPARING,         Set.of(OrderStatus.READY_FOR_PICKUP)),
        Map.entry(OrderStatus.READY_FOR_PICKUP,  Set.of(OrderStatus.DRIVER_ASSIGNED)),
        Map.entry(OrderStatus.DRIVER_ASSIGNED,   Set.of(OrderStatus.PICKED_UP)),
        Map.entry(OrderStatus.PICKED_UP,         Set.of(OrderStatus.IN_TRANSIT)),
        Map.entry(OrderStatus.IN_TRANSIT,        Set.of(OrderStatus.DELIVERED)),
        Map.entry(OrderStatus.DELIVERED,         Set.of(OrderStatus.COMPLETED)),
        Map.entry(OrderStatus.COMPLETED,         Set.of()),
        Map.entry(OrderStatus.CANCELLED,         Set.of())
    );

    /**
     * Returns true if transitioning from currentStatus to newStatus is allowed.
     */
    public static boolean canTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        Set<OrderStatus> allowed = VALID_TRANSITIONS.getOrDefault(currentStatus, Set.of());
        return allowed.contains(newStatus);
    }

    /**
     * Validates and performs a transition, throwing if invalid.
     */
    public static void transition(com.grabfood.order.domain.Order order, OrderStatus newStatus) {
        if (!canTransition(order.getStatus(), newStatus)) {
            throw new IllegalStateException(
                String.format("Invalid order transition: %s -> %s for order %s",
                    order.getStatus(), newStatus, order.getOrderNumber())
            );
        }
        order.setStatus(newStatus);
        order.setUpdatedAt(java.time.LocalDateTime.now());
    }
}
