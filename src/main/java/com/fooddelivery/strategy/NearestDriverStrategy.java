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
        return Math.sqrt(Math.pow(x1 - x2, 2) + Math.pow(y1 - y2, 2));
    }
}