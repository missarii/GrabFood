package com.grabfood.notification.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationListenerService {

    @Autowired
    private ObjectMapper objectMapper;

    @KafkaListener(topics = "order.created", groupId = "notification-service-group")
