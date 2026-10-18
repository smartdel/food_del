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
                double distance = Math.sqrt(
                        Math.pow(driver.getCurrentLatitude() - restaurant.getLatitude(), 2) +
                                Math.pow(driver.getCurrentLongitude() - restaurant.getLongitude(), 2)
                );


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
}