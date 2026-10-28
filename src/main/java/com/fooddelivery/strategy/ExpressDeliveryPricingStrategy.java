package com.fooddelivery.strategy;

public class ExpressDeliveryPricingStrategy implements PricingStrategy {
    private static final double RATE_PER_KM = 1.5;
    private static final double EXPRESS_FEE = 5.0;

    @Override
    public double calculateDeliveryFee(double distanceInKm)
    {
        if (!Double.isFinite(distanceInKm) || distanceInKm < 0) {

            throw new IllegalArgumentException("Distance cannot be negative");
        }
        return (distanceInKm * RATE_PER_KM) + EXPRESS_FEE;
    }
}