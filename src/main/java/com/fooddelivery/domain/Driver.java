package com.fooddelivery.domain;

public class Driver {
    private final Long id;
    private final String name;
    private final String phoneNumber;
    private final String vehicleType;
    private DriverStatus status;
    private double currentLatitude;
    private double currentLongitude;

    public Driver(Long id, String name, String phoneNumber, String vehicleType)
    {
        this.id = id;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.vehicleType = vehicleType;
        this.status = DriverStatus.AVAILABLE;
    }
    public Driver(Long id, String name, String phoneNumber, String vehicleType, double currentLatitude, double currentLongitude)
    {
        this(id, name, phoneNumber, vehicleType);
        this.currentLatitude = currentLatitude;
        this.currentLongitude = currentLongitude;
    }

    public Long getId()
    { return id;}
    public String getName()
    { return name; }
    public String getPhoneNumber()
    { return phoneNumber; }
    public String getVehicleType()
    { return vehicleType; }

    public DriverStatus getStatus()
    { return status; }
    public void setStatus(DriverStatus status)
    { this.status = status; }

    public double getCurrentLatitude()
    { return currentLatitude; }
    public void setCurrentLatitude(double currentLatitude)
    { this.currentLatitude = currentLatitude; }

    public double getCurrentLongitude()
    { return currentLongitude; }
    public void setCurrentLongitude(double currentLongitude)
    { this.currentLongitude = currentLongitude; }

    public boolean isAvailable()
    {
        return this.status == DriverStatus.AVAILABLE;
    }

    public boolean canAcceptOrder(double distanceKm, int itemCount)
    {
        return true;
    }
}