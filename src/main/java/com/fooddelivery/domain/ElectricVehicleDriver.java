package com.fooddelivery.domain;

public class ElectricVehicleDriver extends Driver {

    private double remainingBatteryRangeKm;

    public ElectricVehicleDriver(Long id, String name, String phoneNumber, double remainingBatteryRangeKm)
    {
        super(id, name, phoneNumber, "ELECTRIC_VEHICLE");
        setRemainingBatteryRangeKm(remainingBatteryRangeKm);

    }

    public ElectricVehicleDriver(Long id, String name, String phoneNumber, double latitude, double longitude, double remainingBatteryRangeKm)
    {
        super(id, name, phoneNumber, "ELECTRIC_VEHICLE", latitude, longitude);
        setRemainingBatteryRangeKm(remainingBatteryRangeKm);

    }

    public double getRemainingBatteryRangeKm()
    {
        return remainingBatteryRangeKm;
    }

    public void setRemainingBatteryRangeKm(double remainingBatteryRangeKm)
    {
        if (!Double.isFinite(remainingBatteryRangeKm) || remainingBatteryRangeKm < 0.0) {
            throw new IllegalArgumentException("Battery range must be finite and non-negative");
        }
        this.remainingBatteryRangeKm = remainingBatteryRangeKm;
    }

    @Override
    public boolean canAcceptOrder(double distanceKm, int itemCount)
    {
        return Double.isFinite(distanceKm) && distanceKm >= 0.0
            && itemCount >= 0 && this.remainingBatteryRangeKm >= distanceKm;
    }
}