package com.fooddelivery.observer;

import com.fooddelivery.domain.Order;
import com.fooddelivery.service.NotificationService;

public class RestaurantObserver implements OrderObserver {

    private final NotificationService notificationService;

    public RestaurantObserver(NotificationService notificationService)
    {
        this.notificationService = notificationService;
    }

    @Override
    public void update(Order order, String message)
    {
        if (order != null && order.getRestaurant() != null)
        {
            notificationService.sendNotification("Restaurant", message);
        }
    }
}