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
