package com.grabfood.order.domain;

import java.math.BigDecimal;
import java.util.UUID;

public class OrderRequest {
    private UUID customerId;
    private UUID merchantId;
    private BigDecimal foodAmount;
    private BigDecimal deliveryFee;
    
    public OrderRequest() {}

    public UUID getCustomerId() { return customerId; }
    public void setCustomerId(UUID customerId) { this.customerId = customerId; }
    public UUID getMerchantId() { return merchantId; }
    public void setMerchantId(UUID merchantId) { this.merchantId = merchantId; }
    public BigDecimal getFoodAmount() { return foodAmount; }
    public void setFoodAmount(BigDecimal foodAmount) { this.foodAmount = foodAmount; }
    public BigDecimal getDeliveryFee() { return deliveryFee; }
    public void setDeliveryFee(BigDecimal deliveryFee) { this.deliveryFee = deliveryFee; }
}
