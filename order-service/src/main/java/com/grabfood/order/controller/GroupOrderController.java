package com.grabfood.order.controller;

import com.grabfood.order.domain.group.GroupOrder;
import com.grabfood.order.service.GroupOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST API for the Group Order feature.
 *
 * POST /api/v1/group-orders              → Create a group order session
 * POST /api/v1/group-orders/{id}/join    → Join an existing session
 * POST /api/v1/group-orders/{id}/lock    → Host locks the group (no more joins)
 * GET  /api/v1/group-orders/{id}         → Fetch group state
 */
@RestController
@RequestMapping("/api/v1/group-orders")
public class GroupOrderController {

    @Autowired
    private GroupOrderService groupOrderService;

    @PostMapping
    public ResponseEntity<?> createGroup(
            @RequestParam UUID hostUserId,
            @RequestParam UUID merchantId,
            @RequestParam String hostDisplayName) {
        try {
            GroupOrder group = groupOrderService.createGroupOrder(hostUserId, merchantId, hostDisplayName);
            return ResponseEntity.ok(group);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{groupOrderId}/join")
    public ResponseEntity<?> joinGroup(
            @PathVariable UUID groupOrderId,
            @RequestParam UUID userId,
            @RequestParam String displayName) {
        try {
            GroupOrder group = groupOrderService.joinGroup(groupOrderId, userId, displayName);
            return ResponseEntity.ok(group);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{groupOrderId}/lock")
    public ResponseEntity<?> lockGroup(
            @PathVariable UUID groupOrderId,
            @RequestParam UUID requestingUserId) {
        try {
            GroupOrder group = groupOrderService.lockGroup(groupOrderId, requestingUserId);
            return ResponseEntity.ok(group);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{groupOrderId}")
    public ResponseEntity<?> getGroup(@PathVariable UUID groupOrderId) {
        try {
            return ResponseEntity.ok(groupOrderService.findById(groupOrderId));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
