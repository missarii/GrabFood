package com.grabfood.order.saga;

import com.grabfood.order.domain.Order;
import com.grabfood.order.repository.OrderRepository;
import com.grabfood.order.statemachine.OrderStateMachine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Implements the Order Saga Orchestrator pattern.
