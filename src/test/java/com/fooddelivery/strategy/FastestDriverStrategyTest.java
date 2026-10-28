package com.fooddelivery.strategy;

import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.DriverStatus;
import com.fooddelivery.domain.Restaurant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FastestDriverStrategyTest {

    private static final double LAT = 31.9;
    private static final double LON = 35.2;

    private FastestDriverStrategy strategy;
    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        strategy = new FastestDriverStrategy();
        restaurant = new Restaurant(1L, "Burger House", true, "Downtown", 10.0, LAT, LON);
    }

    private Driver driver(long id, String type, double latOffset) {
        return new Driver(id, "D" + id, "0599000000", type, LAT + latOffset, LON);
    }

    @Test
    void returnsNullForNullOrEmptyDriversOrNullRestaurant() {
        assertNull(strategy.selectDriver(null, restaurant));
        assertNull(strategy.selectDriver(Collections.emptyList(), restaurant));
        assertNull(strategy.selectDriver(List.of(driver(1, "CAR", 0.01)), null));
    }

    @Test
    void skipsNullAndBusyDrivers() {
        Driver busy = driver(1, "CAR", 0.001);
        busy.setStatus(DriverStatus.BUSY);
        Driver available = driver(2, "CAR", 0.05);

        List<Driver> drivers = new ArrayList<>(Arrays.asList(null, busy, available));

        assertSame(available, strategy.selectDriver(drivers, restaurant));
    }

    @Test
    void returnsNullWhenNobodyIsAvailable() {
        Driver busy = driver(1, "CAR", 0.01);
        busy.setStatus(DriverStatus.BUSY);

        assertNull(strategy.selectDriver(List.of(busy), restaurant));
    }

    @Test
    void motorcycleBeatsCloserBicycle() {
        Driver bicycle = driver(1, "BICYCLE", 0.01);
        Driver motorcycle = driver(2, "MOTORCYCLE", 0.03);

        assertSame(motorcycle, strategy.selectDriver(List.of(bicycle, motorcycle), restaurant));
    }

    @Test
    void carBeatsFartherUnknownVehicleAndIsCaseInsensitive() {
        Driver car = driver(1, "car", 0.02);
        Driver truck = driver(2, "TRUCK", 0.04);

        assertSame(car, strategy.selectDriver(List.of(truck, car), restaurant));
    }

    @Test
    void driverWithNullVehicleTypeUsesDefaultSpeed() {
        Driver noType = driver(1, null, 0.01);
        Driver bicycle = driver(2, "BICYCLE", 0.01);

        assertSame(noType, strategy.selectDriver(List.of(bicycle, noType), restaurant));
    }

    @Test
    void nearestWinsWhenSameVehicleType() {
        Driver far = driver(1, "CAR", 0.10);
        Driver near = driver(2, "CAR", 0.01);

        assertSame(near, strategy.selectDriver(List.of(far, near), restaurant));
    }
}