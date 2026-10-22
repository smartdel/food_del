package com.fooddelivery.strategy;

public class PeakHourPricingStrategy implements PricingStrategy {
    private static final double RATE_PER_KM = 1.5;
    private static final double PEAK_MULTIPLIER = 1.5;

    @Override
    public double calculateDeliveryFee(double distanceInKm)
    {
        if (distanceInKm < 0)
        {
            throw new IllegalArgumentException("Distance cannot be negative");
        }
        return (distanceInKm * RATE_PER_KM) * PEAK_MULTIPLIER;
    }
}