package com.fooddelivery.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DriverTypesTest {

    @Test
    @DisplayName("US5.3 & US5.4: BicycleDriver accepts short distance and rejects long distance or heavy items")
    void testBicycleDriverRules() {
        BicycleDriver bicycleDriver = new BicycleDriver(1L, "Sami Bike", "0599000001");

        assertTrue(bicycleDriver.canAcceptOrder(2.5, 3));

        assertFalse(bicycleDriver.canAcceptOrder(4.0, 2));

        assertFalse(bicycleDriver.canAcceptOrder(2.0, 7));
    }

    @Test
    @DisplayName("US5.3 & US5.4: MotorcycleDriver supports medium distance up to 10 km")
    void testMotorcycleDriverRules() {
        MotorcycleDriver motoDriver = new MotorcycleDriver(2L, "Ahmad Moto", "0599000002");

        assertTrue(motoDriver.canAcceptOrder(8.0, 10));

        assertFalse(motoDriver.canAcceptOrder(15.0, 5));
    }

    @Test
    @DisplayName("US5.3 & US5.4: CarDriver supports larger orders and longer distances")
    void testCarDriverRules() {
        CarDriver carDriver = new CarDriver(3L, "Khaled Car", "0599000003");

        assertTrue(carDriver.canAcceptOrder(25.0, 40));

        assertFalse(carDriver.canAcceptOrder(35.0, 10));
    }

    @Test
    @DisplayName("US5.3 & US5.4: ElectricVehicleDriver requires sufficient battery range")
    void testElectricVehicleDriverRules() {
        ElectricVehicleDriver evDriver = new ElectricVehicleDriver(4L, "Noor EV", "0599000004", 15.0);

        assertTrue(evDriver.canAcceptOrder(10.0, 10));

        assertFalse(evDriver.canAcceptOrder(20.0, 5));
    }
}