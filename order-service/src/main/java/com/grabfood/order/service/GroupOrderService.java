package com.grabfood.order.service;

import com.grabfood.order.domain.group.GroupOrder;
import com.grabfood.order.domain.group.GroupOrderParticipant;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

