package com.grabfood.promotion.controller;

import com.grabfood.promotion.domain.Promotion;
import com.grabfood.promotion.service.PromotionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/promotions")
public class PromotionController {

    @Autowired
    private PromotionService promotionService;

    @PostMapping
    public ResponseEntity<Promotion> create(@RequestBody Promotion promotion) {
        return ResponseEntity.ok(promotionService.createPromotion(promotion));
    }

    @GetMapping("/active")
    public ResponseEntity<List<Promotion>> getActive(@RequestParam(required = false) UUID merchantId) {
        return ResponseEntity.ok(promotionService.getActivePromotions(merchantId));
    }

    @PostMapping("/apply")
    public ResponseEntity<?> apply(@RequestParam String code, @RequestParam BigDecimal orderAmount) {
        try {
            BigDecimal discount = promotionService.applyPromotion(code, orderAmount);
            return ResponseEntity.ok().body(new DiscountResponse(code, discount, orderAmount.subtract(discount)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    record DiscountResponse(String code, BigDecimal discountAmount, BigDecimal finalAmount) {}
}
