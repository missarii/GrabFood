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
