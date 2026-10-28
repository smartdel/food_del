package com.fooddelivery.observer;

import com.fooddelivery.domain.Order;
import com.fooddelivery.service.NotificationService;

public class CustomerObserver implements OrderObserver {

    private final NotificationService notificationService;

    public CustomerObserver(NotificationService notificationService)
    {
        if (notificationService == null) {
            throw new IllegalArgumentException("Notification service cannot be null");
        }
        this.notificationService = notificationService;
    }

    @Override
    public void update(Order order, String message)
    {
        if (order != null && order.getCustomer() != null && order.getCustomer().getEmail() != null
                && !order.getCustomer().getEmail().trim().isEmpty()
                && message != null && !message.trim().isEmpty())
        {
            notificationService.sendNotification(order.getCustomer().getEmail(), message);
        }
    }
}