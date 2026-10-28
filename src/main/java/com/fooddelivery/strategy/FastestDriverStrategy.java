package com.fooddelivery.strategy;

import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.DriverStatus;
import com.fooddelivery.domain.Restaurant;
import java.util.List;

public class FastestDriverStrategy implements DriverSelectionStrategy {

    @Override
    public Driver selectDriver(List<Driver> drivers, Restaurant restaurant)
    {
        if (drivers == null || drivers.isEmpty() || restaurant == null)
        {
            return null;
        }

        Driver fastestDriver = null;
        double minTime = Double.MAX_VALUE;

        for (Driver driver : drivers)
        {
            if (driver != null && driver.getStatus() == DriverStatus.AVAILABLE)
            {
                double distance = calculateDistance(
                        driver.getCurrentLatitude(), driver.getCurrentLongitude(),
                        restaurant.getLatitude(), restaurant.getLongitude());


                double speed = 30.0;
                if (driver.getVehicleType() != null)
                {
                    if (driver.getVehicleType().equalsIgnoreCase("CAR"))
                    {
                        speed = 40.0;
                    }
                    else if (driver.getVehicleType().equalsIgnoreCase("MOTORCYCLE"))
                    {
                        speed = 50.0;
                    }
                    else if (driver.getVehicleType().equalsIgnoreCase("BICYCLE"))
                    {
                        speed = 15.0;
                    }
                }

                double estimatedTime = distance / speed;

                if (estimatedTime < minTime)
                {
                    minTime = estimatedTime;
                    fastestDriver = driver;
                }
            }
        }

        return fastestDriver;
    }
    private double calculateDistance(double lat1Degrees, double lon1Degrees,
                                     double lat2Degrees, double lon2Degrees) {
        double lat1 = Math.toRadians(lat1Degrees);
        double lat2 = Math.toRadians(lat2Degrees);
        double deltaLat = Math.toRadians(lat2Degrees - lat1Degrees);
        double deltaLon = Math.toRadians(lon2Degrees - lon1Degrees);
        double a = Math.sin(deltaLat / 2.0) * Math.sin(deltaLat / 2.0)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.sin(deltaLon / 2.0) * Math.sin(deltaLon / 2.0);
        return 6371.0 * 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));
    }
}