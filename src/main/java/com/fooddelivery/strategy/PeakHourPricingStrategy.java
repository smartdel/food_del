package com.fooddelivery.strategy;

public class PeakHourPricingStrategy implements PricingStrategy {
    private static final double RATE_PER_KM = 1.5;
    private final double peakMultiplier;

    public PeakHourPricingStrategy() {
        this(1.5);
    }

    @Override
    public double calculateDeliveryFee(double distanceInKm)
    {
        if (distanceInKm < 0||!Double.isFinite(distanceInKm))
        {
            throw new IllegalArgumentException("Distance cannot be negative");
        }
        return (distanceInKm * RATE_PER_KM) * peakMultiplier;
    }
    public PeakHourPricingStrategy(double peakMultiplier) {
        if (!Double.isFinite(peakMultiplier) || peakMultiplier < 1.0) {
            throw new IllegalArgumentException("Peak-hour multiplier must be finite and at least 1.0");
        }
        this.peakMultiplier = peakMultiplier;
    }
}