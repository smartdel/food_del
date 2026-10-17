package com.fooddelivery.strategy;

import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.Restaurant;
import java.util.List;

public interface DriverSelectionStrategy {
    Driver selectDriver(List<Driver> drivers, Restaurant restaurant);
}