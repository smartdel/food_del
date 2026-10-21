package com.fooddelivery.service;

import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.DriverStatus;
import com.fooddelivery.domain.Order;
import com.fooddelivery.strategy.DriverSelectionStrategy;
import java.util.List;
import com.fooddelivery.observer.OrderNotificationSubject;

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


    public Driver assignDriverToOrder(Order order, List<Driver> availableDrivers)
    {
        if (order == null)
        {
            throw new IllegalArgumentException("Order cannot be null");
        }
        if (order.getRestaurant() == null)
        {
            throw new IllegalArgumentException("Order must have a restaurant");
        }


        Driver selectedDriver = strategy.selectDriver(availableDrivers, order.getRestaurant());


        if (selectedDriver == null)
        {
            throw new IllegalStateException("No available driver found for assignment");
        }


        if (selectedDriver.getStatus() != DriverStatus.AVAILABLE)
        {
            throw new IllegalStateException("Cannot assign a driver who is not available");
        }


        selectedDriver.setStatus(DriverStatus.BUSY);


        order.setAssignedDriver(selectedDriver);
        if (notificationSubject != null)
        {
            notificationSubject.notifyObservers(order, "Driver assigned");
        }

        return selectedDriver;
    }
}