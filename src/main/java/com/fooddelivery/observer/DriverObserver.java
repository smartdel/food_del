package com.fooddelivery.observer;

import com.fooddelivery.domain.Order;
import com.fooddelivery.service.NotificationService;

public class DriverObserver implements OrderObserver {

    private final NotificationService notificationService;

    public DriverObserver(NotificationService notificationService)
    {
        this.notificationService = notificationService;
    }

    @Override
    public void update(Order order, String message)
    {
        if (order != null && order.getAssignedDriver() != null)
        {
            notificationService.sendNotification("Driver", message);
        }
    }
}