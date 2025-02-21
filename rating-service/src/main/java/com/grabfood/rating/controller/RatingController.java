package com.grabfood.rating.controller;

import com.grabfood.rating.domain.Rating;
import com.grabfood.rating.repository.RatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ratings")
public class RatingController {

    @Autowired
    private RatingRepository ratingRepository;

    @PostMapping
    public ResponseEntity<?> submitRating(@RequestBody Rating rating) {
        if (ratingRepository.findByOrderId(rating.getOrderId()).isPresent()) {
            return ResponseEntity.badRequest().body("Rating already submitted for this order");
        }
        if (rating.getFoodRating() < 1 || rating.getFoodRating() > 5
                || rating.getDeliveryRating() < 1 || rating.getDeliveryRating() > 5) {
            return ResponseEntity.badRequest().body("Ratings must be between 1 and 5");
        }
        return ResponseEntity.ok(ratingRepository.save(rating));
    }

    @GetMapping("/merchant/{merchantId}")
    public ResponseEntity<List<Rating>> getMerchantRatings(@PathVariable UUID merchantId) {
        return ResponseEntity.ok(ratingRepository.findByMerchantId(merchantId));
    }

    @GetMapping("/merchant/{merchantId}/avg")
    public ResponseEntity<?> getMerchantAvg(@PathVariable UUID merchantId) {
        Double avg = ratingRepository.avgFoodRatingByMerchant(merchantId);
        return ResponseEntity.ok().body(new AvgRatingResponse(merchantId, avg != null ? avg : 0.0));
    }

    @GetMapping("/driver/{driverId}/avg")
    public ResponseEntity<?> getDriverAvg(@PathVariable UUID driverId) {
        Double avg = ratingRepository.avgDeliveryRatingByDriver(driverId);
        return ResponseEntity.ok().body(new AvgRatingResponse(driverId, avg != null ? avg : 0.0));
    }

    record AvgRatingResponse(UUID entityId, Double averageRating) {}
}
