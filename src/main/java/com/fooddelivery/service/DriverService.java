package com.fooddelivery.service;

import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.DriverStatus;
import com.fooddelivery.domain.Order;
import com.fooddelivery.strategy.DriverSelectionStrategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.fooddelivery.observer.OrderNotificationSubject;
import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderStatus;
public class DriverService
{

    private DriverSelectionStrategy strategy;
    private OrderNotificationSubject notificationSubject;

    public DriverService(DriverSelectionStrategy strategy)
    {
        if (strategy == null)
        {
            throw new IllegalArgumentException("Strategy cannot be null");
        }
        this.strategy = strategy;
    }

    public DriverService(DriverSelectionStrategy strategy, OrderNotificationSubject notificationSubject)
    {
        this(strategy);
        this.notificationSubject = notificationSubject;
    }


    public void setNotificationSubject(OrderNotificationSubject notificationSubject)
    {
        this.notificationSubject = notificationSubject;
    }

    public void setStrategy(DriverSelectionStrategy strategy)
    {
        if (strategy == null)
        {
            throw new IllegalArgumentException("Strategy cannot be null");
        }
        this.strategy = strategy;
    }

    public DriverSelectionStrategy getStrategy()
    {
        return strategy;
    }

    public Driver assignDriverToOrder(
            Order order, List<Driver> availableDrivers) {

        validateOrder(order);

        List<Driver> eligibleDrivers =
                findEligibleDrivers(order, availableDrivers);

        Driver selectedDriver = strategy.selectDriver(
                Collections.unmodifiableList(eligibleDrivers),
                order.getRestaurant());

        if (selectedDriver == null) {
            throw new IllegalStateException(
                    "No available driver found for assignment");
        }

        if (selectedDriver.getStatus() != DriverStatus.AVAILABLE) {
            throw new IllegalStateException(
                    "Cannot assign a driver who is not available");
        }

        if (selectedDriver.getStatus() != DriverStatus.AVAILABLE
                || !eligibleDrivers.contains(selectedDriver)) {
            throw new IllegalStateException(
                    "Selected driver is not eligible for this order");
        }

        selectedDriver.setStatus(DriverStatus.BUSY);

        order.setAssignedDriver(selectedDriver);

        if (notificationSubject != null) {
            notificationSubject.notifyObservers(
                    order, "Driver assigned");
        }

        return selectedDriver;
    }
    private void validateOrder(Order order) {

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order cannot be null");
        }

        OrderStatus status = order.getOrderStatus();

        if (status == OrderStatus.OUT_FOR_DELIVERY
                || status == OrderStatus.DELIVERED
                || status == OrderStatus.CANCELLED) {

            throw new IllegalStateException(
                    "Cannot assign a driver to an order with status: "
                            + status);
        }

        if (order.getRestaurant() == null) {
            throw new IllegalArgumentException(
                    "Order must have a restaurant");
        }
    }
    private List<Driver> findEligibleDrivers(
            Order order, List<Driver> availableDrivers) {

        List<Driver> eligibleDrivers = new ArrayList<>();

        if (availableDrivers == null) {
            return eligibleDrivers;
        }

        int itemCount = order.getOrderitems() == null
                ? 0 : order.getOrderitems().size();

        for (Driver candidate : availableDrivers) {

            if (candidate == null
                    || candidate.getStatus() != DriverStatus.AVAILABLE) {
                continue;
            }

            double distance = calculateDistance(
                    candidate, order.getRestaurant());

            if (candidate.canAcceptOrder(distance, itemCount)) {
                eligibleDrivers.add(candidate);
            }
        }

        return eligibleDrivers;
    }


    private double calculateDistance(Driver driver, com.fooddelivery.domain.Restaurant restaurant) {
        double lat1 = Math.toRadians(driver.getCurrentLatitude());
        double lat2 = Math.toRadians(restaurant.getLatitude());
        double deltaLat = Math.toRadians(restaurant.getLatitude() - driver.getCurrentLatitude());
        double deltaLon = Math.toRadians(restaurant.getLongitude() - driver.getCurrentLongitude());
        double a = Math.sin(deltaLat / 2.0) * Math.sin(deltaLat / 2.0)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.sin(deltaLon / 2.0) * Math.sin(deltaLon / 2.0);
        return 6371.0 * 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));
    }
}