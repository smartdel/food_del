package com.fooddelivery.strategy;

public class PromotionalPricingStrategy implements PricingStrategy {
    private static final double RATE_PER_KM = 1.5;
    private final double discountRate;

    public PromotionalPricingStrategy()
    {

        this.discountRate = 0.20;
    }

    public PromotionalPricingStrategy(double discountRate)
    {
        if (!Double.isFinite(discountRate) || discountRate < 0.0 || discountRate > 1.0) {
            throw new IllegalArgumentException("Discount rate must be between 0 and 1");
        }
        this.discountRate = discountRate;
    }

    @Override
    public double calculateDeliveryFee(double distanceInKm)
    {
        if (distanceInKm < 0|| !Double.isFinite(distanceInKm))
        {
            throw new IllegalArgumentException("Distance cannot be negative");
        }
        return distanceInKm * RATE_PER_KM;
    }

    @Override
    public double calculateDiscount(double subtotal)
    {
        if (subtotal <= 0||!Double.isFinite(subtotal))
        {
            return 0.0;
        }
        return subtotal * discountRate;
    }
}