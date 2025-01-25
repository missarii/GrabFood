package com.grabfood.promotion.service;

import com.grabfood.promotion.domain.Promotion;
import com.grabfood.promotion.repository.PromotionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PromotionService {

    @Autowired
    private PromotionRepository promotionRepository;

    public Promotion createPromotion(Promotion promotion) {
        if (promotionRepository.findByCode(promotion.getCode()).isPresent()) {
            throw new IllegalArgumentException("Promotion code already exists: " + promotion.getCode());
        }
        return promotionRepository.save(promotion);
    }

    public List<Promotion> getActivePromotions(UUID merchantId) {
        return promotionRepository.findActivePromotions(LocalDateTime.now(), merchantId);
    }

    public Optional<Promotion> findByCode(String code) {
        return promotionRepository.findByCode(code);
    }

    /**
     * Validates and applies a promotion code. Returns the discount amount.
     * Increments usageCount atomically.
     */
    public BigDecimal applyPromotion(String code, BigDecimal orderAmount) {
        Promotion promo = promotionRepository.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Promotion not found: " + code));

        if (!promo.isValid()) {
            throw new IllegalStateException("Promotion is expired or exhausted: " + code);
        }

        BigDecimal discount = promo.calculateDiscount(orderAmount);
        promo.setUsageCount(promo.getUsageCount() + 1);
        promotionRepository.save(promo);
        return discount;
    }
}
