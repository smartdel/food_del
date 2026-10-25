package com.fooddelivery.domain;

public class ElectricVehicleDriver extends Driver {

    private double remainingBatteryRangeKm;

    public ElectricVehicleDriver(Long id, String name, String phoneNumber, double remainingBatteryRangeKm)
    {
        super(id, name, phoneNumber, "ELECTRIC_VEHICLE");
        this.remainingBatteryRangeKm = remainingBatteryRangeKm;
    }

    public ElectricVehicleDriver(Long id, String name, String phoneNumber, double latitude, double longitude, double remainingBatteryRangeKm)
    {
        super(id, name, phoneNumber, "ELECTRIC_VEHICLE", latitude, longitude);
        this.remainingBatteryRangeKm = remainingBatteryRangeKm;
    }

    public double getRemainingBatteryRangeKm()
    {
        return remainingBatteryRangeKm;
    }

    public void setRemainingBatteryRangeKm(double remainingBatteryRangeKm)
    {
        this.remainingBatteryRangeKm = remainingBatteryRangeKm;
    }

    @Override
    public boolean canAcceptOrder(double distanceKm, int itemCount)
    {
        return this.remainingBatteryRangeKm >= distanceKm;
    }
}