package com.grabfood.rating.repository;

import com.grabfood.rating.domain.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RatingRepository extends JpaRepository<Rating, UUID> {
    Optional<Rating> findByOrderId(UUID orderId);
    List<Rating> findByMerchantId(UUID merchantId);
    List<Rating> findByDriverId(UUID driverId);

    @Query("SELECT AVG(r.foodRating) FROM Rating r WHERE r.merchantId = :merchantId")
    Double avgFoodRatingByMerchant(UUID merchantId);

    @Query("SELECT AVG(r.deliveryRating) FROM Rating r WHERE r.driverId = :driverId")
    Double avgDeliveryRatingByDriver(UUID driverId);
}
