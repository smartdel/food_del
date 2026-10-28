package com.fooddelivery.strategy;

public class NormalPricingStrategy implements PricingStrategy {
    private static final double RATE_PER_KM = 1.5;

    @Override
    public double calculateDeliveryFee(double distanceInKm)
    {
        if (distanceInKm < 0 ||!Double.isFinite(distanceInKm) )
        {
            throw new IllegalArgumentException("Distance cannot be negative");
        }
        return distanceInKm * RATE_PER_KM;
    }
}