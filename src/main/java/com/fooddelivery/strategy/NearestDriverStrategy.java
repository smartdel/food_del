package com.fooddelivery.strategy;

import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.DriverStatus;
import com.fooddelivery.domain.Restaurant;
import java.util.List;

public class NearestDriverStrategy implements DriverSelectionStrategy {

    @Override
    public Driver selectDriver(List<Driver> drivers, Restaurant restaurant)
    {
        if (drivers == null || drivers.isEmpty() || restaurant == null)
        {
            return null;
        }

        Driver nearestDriver = null;
        double minDistance = Double.MAX_VALUE;

        for (Driver driver : drivers)
        {

            if (driver != null && driver.getStatus() == DriverStatus.AVAILABLE)
            {
                double distance = calculateDistance(
                        driver.getCurrentLatitude(), driver.getCurrentLongitude(),
                        restaurant.getLatitude(), restaurant.getLongitude()
                );


                if (distance < minDistance)
                {
                    minDistance = distance;
                    nearestDriver = driver;
                }
            }
        }

        return nearestDriver;
    }


    private double calculateDistance(double x1, double y1, double x2, double y2)
    {
        double lat1 = Math.toRadians(x1);
        double lat2 = Math.toRadians(x2);
        double deltaLat = Math.toRadians(x2 - x1);
        double deltaLon = Math.toRadians(y2 - y1);
        double a = Math.sin(deltaLat / 2.0) * Math.sin(deltaLat / 2.0)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.sin(deltaLon / 2.0) * Math.sin(deltaLon / 2.0);
        return 6371.0 * 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));
    }
}