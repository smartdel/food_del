package com.fooddelivery.strategy;

public interface PricingStrategy {
    double calculateDeliveryFee(double distanceInKm);
    default double calculateDiscount(double subtotal)
    {
        return 0.0;
    }
}