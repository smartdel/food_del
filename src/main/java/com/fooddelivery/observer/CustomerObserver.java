package com.fooddelivery.observer;

import com.fooddelivery.domain.Order;
import com.fooddelivery.service.NotificationService;

public class CustomerObserver implements OrderObserver {

    private final NotificationService notificationService;

    public CustomerObserver(NotificationService notificationService)
    {
        this.notificationService = notificationService;
    }

    @Override
    public void update(Order order, String message)
    {
        if (order != null && order.getCustomer() != null)
        {
            notificationService.sendNotification("Customer", message);
        }
    }
}