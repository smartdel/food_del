package com.fooddelivery.service;

import com.fooddelivery.domain.*;
import com.fooddelivery.strategy.FastestDriverStrategy;
import com.fooddelivery.strategy.NearestDriverStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DriverServiceTest {

    private DriverService driverService;
    private Restaurant restaurant;
    private Customer customer;
    private Order order;
    private List<Driver> drivers;

    @BeforeEach
    void setUp()
    {

        restaurant = new Restaurant(1L, "Pizza House", true, "Zone A", 20.0, 0.0, 0.0);
        Address address = new Address("Main St", "Ramallah", "Zone A");
        customer = new Customer(1L, "Salsabeel", "salsabeel@test.com", "pass123", address);
        order = new Order(101L, customer, restaurant);


        drivers = new ArrayList<>();

        drivers.add(new Driver(1L, "Ahmad", "0599111111", "CAR", 1.0, 0.0));

        drivers.add(new Driver(2L, "Khaled", "0599222222", "CAR", 10.0, 0.0));


        driverService = new DriverService(new NearestDriverStrategy());
    }

    @Test
    void testAssignDriverSuccessfully_NearestStrategy()
    {

        Driver assigned = driverService.assignDriverToOrder(order, drivers);

        assertNotNull(assigned);
        assertEquals("Ahmad", assigned.getName(), "Should pick the nearest driver (Ahmad)");
        assertEquals(DriverStatus.BUSY, assigned.getStatus(), "Driver status should become BUSY");
        assertEquals(assigned, order.getAssignedDriver(), "Order should record the assigned driver");
    }

    @Test
    void testAssignDriverFails_WhenNoDriversAvailable()
    {

        for (Driver driver : drivers)
        {
            driver.setStatus(DriverStatus.BUSY);
        }


        assertThrows(IllegalStateException.class, () -> {
            driverService.assignDriverToOrder(order, drivers);
        });
    }

    @Test
    void testSwitchStrategyToFastestDriver()
    {

        driverService.setStrategy(new FastestDriverStrategy());


        Driver motoDriver = new Driver(3L, "Sami", "0599333333", "MOTORCYCLE", 2.0, 0.0);
        drivers.add(motoDriver);

        Driver assigned = driverService.assignDriverToOrder(order, drivers);
        assertNotNull(assigned);
    }
}