package com.fooddelivery.domain;

public class MotorcycleDriver extends Driver {

    private static final double MAX_DISTANCE_KM = 10.0;
    private static final int MAX_ITEM_COUNT = 15;

    public MotorcycleDriver(Long id, String name, String phoneNumber)
    {
        super(id, name, phoneNumber, "MOTORCYCLE");
    }

    public MotorcycleDriver(Long id, String name, String phoneNumber, double latitude, double longitude)
    {
        super(id, name, phoneNumber, "MOTORCYCLE", latitude, longitude);
    }

    @Override
    public boolean canAcceptOrder(double distanceKm, int itemCount)
    {
        return Double.isFinite(distanceKm) && distanceKm >= 0.0
                && itemCount >= 0 && distanceKm <= MAX_DISTANCE_KM
                && itemCount <= MAX_ITEM_COUNT;
    }
}